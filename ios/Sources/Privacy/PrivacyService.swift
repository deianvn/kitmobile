import Foundation
import KitMobileCore

public struct PrivacyConfig: Sendable {
    public let privacyPolicyURL: URL?

    public init(privacyPolicyURL: URL? = nil) {
        self.privacyPolicyURL = privacyPolicyURL
    }
}

public enum ConsentDecision: Sendable { case unknown, denied, granted }
public enum AdRequestEligibility: Sendable { case unknown, restricted, allowed }
public enum PrivacyOptionsAvailability: Sendable { case unavailable, available, required }
public enum PrivacyOptionsResult: Sendable { case displayed, unavailable, alreadyShowing, failed }

public struct ConsentState: Equatable, Sendable {
    public let analytics: ConsentDecision
    public let adRequests: AdRequestEligibility
    public let privacyOptions: PrivacyOptionsAvailability

    public init(
        analytics: ConsentDecision = .unknown,
        adRequests: AdRequestEligibility = .unknown,
        privacyOptions: PrivacyOptionsAvailability = .unavailable
    ) {
        self.analytics = analytics
        self.adRequests = adRequests
        self.privacyOptions = privacyOptions
    }
}

@MainActor
public protocol PrivacyService {
    var consentState: ConsentState { get }
    var isPrivacyOptionsRequired: Bool { get }
    func showOptions(onComplete: @escaping (PrivacyOptionsResult) -> Void)
    func withdrawAnalyticsConsent()
}

public extension PrivacyService {
    var isPrivacyOptionsRequired: Bool { consentState.privacyOptions == .required }
}

@MainActor
package protocol PrivacyProvider {
    func start(onConsentChanged: @escaping @MainActor (ConsentState) -> Void) throws
    func onForeground(_ host: PresentationHost) throws
    func showOptions(
        from host: PresentationHost,
        onPresented: @escaping @MainActor () -> Void,
        onComplete: @escaping @MainActor (PrivacyOptionsResult) -> Void
    ) throws
    func withdrawAnalyticsConsent() throws
}
