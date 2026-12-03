import KitMobileAdvertising
import KitMobileAnalytics
import KitMobileCore
import KitMobileCrossPromotion
import KitMobilePrivacy

public typealias AdFrequencyConfig = KitMobileAdvertising.AdFrequencyConfig
public typealias AdMixConfig = KitMobileAdvertising.AdMixConfig
public typealias AdResult = KitMobileAdvertising.AdResult
public typealias AdReward = KitMobileAdvertising.AdReward
public typealias AdStrategy = KitMobileAdvertising.AdStrategy
public typealias AdvertisingConfig = KitMobileAdvertising.AdvertisingConfig
public typealias AdvertisingService = KitMobileAdvertising.AdvertisingService
public typealias RewardedAdResult = KitMobileAdvertising.RewardedAdResult
public typealias AnalyticsConfig = KitMobileAnalytics.AnalyticsConfig
public typealias AnalyticsParameters = KitMobileAnalytics.AnalyticsParameters
public typealias AnalyticsService = KitMobileAnalytics.AnalyticsService
public typealias GameAnalyticsEvents = KitMobileAnalytics.GameAnalyticsEvents
public typealias AppAudience = KitMobileCore.AppAudience
public typealias FullScreenContent = KitMobileCore.FullScreenContent
public typealias FullScreenContentListener = KitMobileCore.FullScreenContentListener
public typealias KitMobileLogger = KitMobileCore.KitMobileLogger
public typealias LogLevel = KitMobileCore.LogLevel
public typealias Subscription = KitMobileCore.Subscription
public typealias CrossPromotionConfig = KitMobileCrossPromotion.CrossPromotionConfig
public typealias PromotionCacheConfig = KitMobileCrossPromotion.PromotionCacheConfig
public typealias AdRequestEligibility = KitMobilePrivacy.AdRequestEligibility
public typealias ConsentDecision = KitMobilePrivacy.ConsentDecision
public typealias ConsentState = KitMobilePrivacy.ConsentState
public typealias PrivacyConfig = KitMobilePrivacy.PrivacyConfig
public typealias PrivacyOptionsAvailability = KitMobilePrivacy.PrivacyOptionsAvailability
public typealias PrivacyOptionsResult = KitMobilePrivacy.PrivacyOptionsResult
public typealias PrivacyService = KitMobilePrivacy.PrivacyService

public extension AnalyticsService {
    func log(event: String) { log(event: event, parameters: [:]) }
    func logScreen(name: String) { logScreen(name: name, screenClass: nil) }
}

public extension AdvertisingService {
    func showInterstitial(onComplete: @escaping (AdResult) -> Void) {
        showInterstitial(placement: "default", onComplete: onComplete)
    }

    func showRewarded(onComplete: @escaping (RewardedAdResult) -> Void) {
        showRewarded(placement: "default", onComplete: onComplete)
    }

    func isInterstitialAvailable() -> Bool { isInterstitialAvailable(placement: "default") }
    func isRewardedAvailable() -> Bool { isRewardedAvailable(placement: "default") }
}

public extension PrivacyService {
    func showOptions() { showOptions { _ in } }
}
