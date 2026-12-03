import KitMobileCore
import KitMobilePrivacy

@MainActor
final class PrivacyController: PrivacyService {
    private let currentHost: () -> PresentationHost?
    private let fullScreen: FullScreenCoordinator
    private let provider: (any PrivacyProvider)?
    private let logger: KitMobileLogger?
    private let onConsentChanged: (ConsentState) -> Void
    private(set) var consentState = ConsentState()

    init(
        currentHost: @escaping () -> PresentationHost?,
        fullScreen: FullScreenCoordinator,
        provider: (any PrivacyProvider)?,
        logger: KitMobileLogger?,
        onConsentChanged: @escaping (ConsentState) -> Void
    ) {
        self.currentHost = currentHost
        self.fullScreen = fullScreen
        self.provider = provider
        self.logger = logger
        self.onConsentChanged = onConsentChanged
    }

    func start() {
        do {
            try provider?.start { [weak self] in self?.updateConsent($0) }
        } catch {
            logger?(.warning, "Privacy initialization failed")
        }
    }

    func onForeground(_ host: PresentationHost) {
        do {
            try provider?.onForeground(host)
        } catch {
            logger?(.warning, "Privacy foreground update failed")
        }
    }

    func withdrawAnalyticsConsent() {
        updateConsent(ConsentState(
            analytics: .denied, adRequests: consentState.adRequests, privacyOptions: consentState.privacyOptions
        ))
        do {
            try provider?.withdrawAnalyticsConsent()
        } catch {
            logger?(.warning, "Privacy withdrawal failed")
        }
    }

    private func updateConsent(_ snapshot: ConsentState) {
        consentState = snapshot
        onConsentChanged(snapshot)
        logger?(.debug, "Consent state updated")
    }

    func showOptions(onComplete: @escaping (PrivacyOptionsResult) -> Void) {
        guard let provider, let host = currentHost(), consentState.privacyOptions != .unavailable else {
            onComplete(.unavailable)
            return
        }
        guard let presentation = fullScreen.reserve(.privacy) else {
            onComplete(.alreadyShowing)
            return
        }

        let finish: @MainActor (PrivacyOptionsResult) -> Void = { result in
            presentation.complete {
                onComplete(result == .displayed && !presentation.wasPresented ? .failed : result)
            }
        }
        do {
            try provider.showOptions(from: host, onPresented: presentation.presented, onComplete: finish)
        } catch {
            logger?(.warning, "Privacy options presentation failed")
            finish(.failed)
        }
    }
}
