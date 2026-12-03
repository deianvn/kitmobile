import KitMobileAdvertising
import KitMobileAnalytics
import KitMobileCore
import KitMobilePrivacy
import Testing
@testable import KitMobile

@MainActor
struct KitMobileTests {
    @Test
    func consentIsIndependentAndWithdrawalStopsAnalytics() {
        let analytics = FakeAnalyticsProvider()
        let privacy = FakePrivacyProvider(.init(adRequests: .allowed))
        let runtime = Runtime(
            config: KitMobileConfig(analytics: .init(enabled: true)),
            fullScreen: FullScreenCoordinator(),
            currentHost: { nil },
            analyticsProvider: analytics,
            privacyProvider: privacy
        )
        runtime.start()

        runtime.analytics.log(event: "before_consent")
        privacy.publish(.init(analytics: .granted))
        runtime.analytics.log(event: "after_consent")
        runtime.privacy.withdrawAnalyticsConsent()
        runtime.analytics.log(event: "after_withdrawal")

        #expect(analytics.consentUpdates == [false, true, false])
        #expect(analytics.events == ["after_consent"])
        #expect(runtime.privacy.consentState.analytics == .denied)
    }

    @Test
    func failingConsentUpdateDoesNotOpenTheAnalyticsGate() {
        let analytics = FakeAnalyticsProvider()
        analytics.failConsentUpdate = true
        let service = ConsentGatedAnalytics(provider: analytics, logger: nil)
        service.updateConsent(true)
        service.log(event: "level_complete")
        #expect(analytics.events.isEmpty)
    }

    @Test
    func commercialProvidersRequireConsentAndPromotionCannotReward() {
        let host = PresentationHost()
        let commercial = FakeAdProvider(.commercial)
        let promotion = FakeAdProvider(.crossPromotion)
        let ads = AdvertisingController(
            currentHost: { host }, fullScreen: FullScreenCoordinator(), logger: nil,
            eligibility: { .restricted }, providerFor: { $0 == .interstitial ? commercial : promotion }
        )

        var results: [AdResult] = []
        ads.showInterstitial { results.append($0) }
        ads.showRewarded { results.append($0.result) }
        #expect(results == [.consentRestricted, .unavailable])
        #expect(commercial.presentations == 0)
        #expect(promotion.presentations == 0)
    }

    @Test
    func privacyAndAdsShareOneSlotAndSuppressDuplicateCompletions() {
        let host = PresentationHost()
        let fullScreen = FullScreenCoordinator()
        let events = FakeFullScreenListener()
        let subscription = fullScreen.addListener(events)
        defer { subscription.cancel() }
        let ad = FakeAdProvider(.commercial)
        let privacy = FakePrivacyProvider(.init(adRequests: .allowed, privacyOptions: .required))
        let runtime = Runtime(
            config: KitMobileConfig(advertising: .init(strategy: .admobOnly)),
            fullScreen: fullScreen, currentHost: { host }, privacyProvider: privacy, providerFor: { _ in ad }
        )
        runtime.start()

        var results: [RewardedAdResult] = []
        var privacyResults: [PrivacyOptionsResult] = []
        runtime.ads.showRewarded { results.append($0) }
        runtime.privacy.showOptions { privacyResults.append($0) }
        ad.onPresented?()
        ad.onPresented?()
        ad.onComplete?(.displayed, nil)
        ad.onComplete?(.displayed, AdReward(amount: 1, type: "coin"))

        #expect(events.started == [.rewarded])
        #expect(events.finished == [.rewarded])
        #expect(results == [RewardedAdResult(result: .displayed)])
        #expect(privacyResults == [.alreadyShowing])

        runtime.privacy.showOptions { privacyResults.append($0) }
        runtime.ads.showRewarded { results.append($0) }
        privacy.onPresented?()
        privacy.onComplete?(.displayed)
        privacy.onComplete?(.failed)
        #expect(results.last?.result == .alreadyShowing)
        #expect(privacyResults == [.alreadyShowing, .displayed])
        #expect(events.started == [.rewarded, .privacy])
        #expect(events.finished == [.rewarded, .privacy])
    }

    @Test
    func providerConfirmedRewardIsReturned() {
        let host = PresentationHost()
        let provider = FakeAdProvider(.commercial)
        let ads = AdvertisingController(
            currentHost: { host }, fullScreen: FullScreenCoordinator(), logger: nil,
            eligibility: { .allowed }, providerFor: { _ in provider }
        )
        var result: RewardedAdResult?
        ads.showRewarded { result = $0 }
        provider.onPresented?()
        let reward = AdReward(amount: 1, type: "coin")
        provider.onComplete?(.displayed, reward)
        #expect(result?.rewardEarned == true)
        #expect(result?.reward == reward)
    }

    @Test
    func synchronousDismissalDuringStartFinishesAfterAllStartListeners() throws {
        let coordinator = FullScreenCoordinator()
        let presentation = try #require(coordinator.reserve(.privacy))
        let dismissing = FakeFullScreenListener()
        let observer = FakeFullScreenListener()
        var events: [String] = []
        dismissing.didStart = { presentation.complete { events.append("complete") } }
        observer.didStart = { events.append("start") }
        observer.didFinish = { events.append("finish") }
        let subscriptions = [coordinator.addListener(dismissing), coordinator.addListener(observer)]
        defer { subscriptions.forEach { $0.cancel() } }

        presentation.presented()

        #expect(events == ["start", "finish", "complete"])
        #expect(!coordinator.isBusy)
    }
}

@MainActor
private final class FakeAnalyticsProvider: AnalyticsProvider {
    var consentUpdates: [Bool] = []
    var events: [String] = []
    var failConsentUpdate = false

    func setAnalyticsConsent(granted: Bool) throws {
        if failConsentUpdate { throw FakeProviderError.unavailable }
        consentUpdates.append(granted)
    }

    func log(event: String, parameters: AnalyticsParameters) { events.append(event) }
    func setUserProperty(name: String, value: String?) { events.append(name) }
    func logScreen(name: String, screenClass: String?) { events.append(name) }
}

@MainActor
private final class FakePrivacyProvider: PrivacyProvider {
    private var state: ConsentState
    private var onConsentChanged: (@MainActor (ConsentState) -> Void)?
    var onPresented: (@MainActor () -> Void)?
    var onComplete: (@MainActor (PrivacyOptionsResult) -> Void)?

    init(_ state: ConsentState) {
        self.state = state
    }

    func start(onConsentChanged: @escaping @MainActor (ConsentState) -> Void) {
        self.onConsentChanged = onConsentChanged
        onConsentChanged(state)
    }

    func publish(_ state: ConsentState) {
        self.state = state
        onConsentChanged?(state)
    }

    func onForeground(_ host: PresentationHost) {}

    func showOptions(
        from host: PresentationHost,
        onPresented: @escaping @MainActor () -> Void,
        onComplete: @escaping @MainActor (PrivacyOptionsResult) -> Void
    ) {
        self.onPresented = onPresented
        self.onComplete = onComplete
    }

    func withdrawAnalyticsConsent() {
        publish(.init(analytics: .denied, adRequests: state.adRequests, privacyOptions: state.privacyOptions))
    }
}

@MainActor
private final class FakeAdProvider: AdProvider {
    let kind: AdProviderKind
    var presentations = 0
    var onPresented: (@MainActor () -> Void)?
    var onComplete: (@MainActor (AdResult, AdReward?) -> Void)?

    init(_ kind: AdProviderKind) {
        self.kind = kind
    }

    func isReady(_ format: AdFormat) -> Bool { true }

    func present(
        from host: PresentationHost,
        format: AdFormat,
        placement: String,
        onPresented: @escaping @MainActor () -> Void,
        onComplete: @escaping @MainActor (AdResult, AdReward?) -> Void
    ) {
        presentations += 1
        self.onPresented = onPresented
        self.onComplete = onComplete
    }
}

@MainActor
private final class FakeFullScreenListener: FullScreenContentListener {
    var started: [FullScreenContent] = []
    var finished: [FullScreenContent] = []
    var didStart: (() -> Void)?
    var didFinish: (() -> Void)?

    func onFullScreenContentStarted(_ content: FullScreenContent) {
        started.append(content)
        didStart?()
    }

    func onFullScreenContentFinished(_ content: FullScreenContent) {
        finished.append(content)
        didFinish?()
    }
}

private enum FakeProviderError: Error { case unavailable }
