import KitMobileAnalytics
import KitMobileCore

@MainActor
final class ConsentGatedAnalytics: AnalyticsService {
    private let provider: (any AnalyticsProvider)?
    private let logger: KitMobileLogger?
    private var granted: Bool?

    init(provider: (any AnalyticsProvider)?, logger: KitMobileLogger?) {
        self.provider = provider
        self.logger = logger
    }

    func updateConsent(_ consent: Bool) {
        guard let provider, granted != consent else { return }
        granted = nil
        do {
            try provider.setAnalyticsConsent(granted: consent)
            granted = consent
        } catch {
            logger?(.warning, "Analytics consent update failed")
        }
    }

    func log(event: String, parameters: AnalyticsParameters) {
        guard granted == true else { return }
        provider?.log(event: event, parameters: parameters)
    }

    func setUserProperty(name: String, value: String?) {
        guard granted == true else { return }
        provider?.setUserProperty(name: name, value: value)
    }

    func logScreen(name: String, screenClass: String?) {
        guard granted == true else { return }
        provider?.logScreen(name: name, screenClass: screenClass)
    }
}
