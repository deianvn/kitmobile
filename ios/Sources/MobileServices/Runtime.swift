import KitMobileAdvertising
import KitMobileAnalytics
import KitMobileCore
import KitMobilePrivacy

@MainActor
final class Runtime {
    let analytics: ConsentGatedAnalytics
    let privacy: PrivacyController
    let ads: AdvertisingController
    private let logger: KitMobileLogger?

    init(
        config: KitMobileConfig,
        fullScreen: FullScreenCoordinator,
        currentHost: @escaping () -> PresentationHost?,
        analyticsProvider: (any AnalyticsProvider)? = nil,
        privacyProvider: (any PrivacyProvider)? = nil,
        providerFor: @escaping (AdFormat) -> (any AdProvider)? = { _ in nil }
    ) {
        logger = config.logger
        let general = config.audience == .general
        let analytics = ConsentGatedAnalytics(
            provider: general && config.analytics.enabled ? analyticsProvider : nil,
            logger: config.logger
        )
        self.analytics = analytics
        let privacy = PrivacyController(
            currentHost: currentHost, fullScreen: fullScreen, provider: privacyProvider, logger: config.logger
        ) { snapshot in
            analytics.updateConsent(snapshot.analytics == .granted)
        }
        self.privacy = privacy
        ads = AdvertisingController(
            currentHost: currentHost, fullScreen: fullScreen, logger: config.logger,
            eligibility: { general ? privacy.consentState.adRequests : .restricted },
            providerFor: general && config.advertising.strategy != .disabled ? providerFor : { _ in nil }
        )
    }

    func start() {
        analytics.updateConsent(false)
        privacy.start()
        logger?(.debug, "KitMobile initialized")
    }
}
