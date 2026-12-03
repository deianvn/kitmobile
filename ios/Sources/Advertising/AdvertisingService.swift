import KitMobileCore

public enum AdResult: Sendable {
    case displayed, unavailable, noForeground, frequencyLimited, consentRestricted, alreadyShowing, failed
}

public struct AdReward: Equatable, Sendable {
    public let amount: Int
    public let type: String

    public init(amount: Int, type: String) {
        self.amount = amount
        self.type = type
    }
}

public struct RewardedAdResult: Equatable, Sendable {
    public let result: AdResult
    public let reward: AdReward?
    public var rewardEarned: Bool { reward != nil }

    public init(result: AdResult, reward: AdReward? = nil) {
        self.result = result
        self.reward = reward
    }
}

@MainActor
public protocol AdvertisingService {
    func showInterstitial(placement: String, onComplete: @escaping (AdResult) -> Void)
    func showRewarded(placement: String, onComplete: @escaping (RewardedAdResult) -> Void)
    func isInterstitialAvailable(placement: String) -> Bool
    func isRewardedAvailable(placement: String) -> Bool
    func registerAction()
}

package enum AdFormat { case interstitial, rewarded }
package enum AdProviderKind { case commercial, crossPromotion }

@MainActor
package protocol AdProvider {
    var kind: AdProviderKind { get }
    func isReady(_ format: AdFormat) -> Bool

    func present(
        from host: PresentationHost,
        format: AdFormat,
        placement: String,
        onPresented: @escaping @MainActor () -> Void,
        onComplete: @escaping @MainActor (AdResult, AdReward?) -> Void
    ) throws
}
