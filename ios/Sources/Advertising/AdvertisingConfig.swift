public enum AdStrategy: Sendable {
    case disabled, admobOnly, crossPromotionOnly
    case admobWithCrossPromotionFallback, crossPromotionWithAdmobFallback, mixed
}

public struct AdMixConfig: Sendable {
    public let admobWeight: UInt
    public let crossPromotionWeight: UInt

    public init(admobWeight: UInt = 30, crossPromotionWeight: UInt = 70) {
        self.admobWeight = admobWeight
        self.crossPromotionWeight = crossPromotionWeight
    }
}

public struct AdFrequencyConfig: Sendable {
    public let minimumIntervalSeconds: UInt
    public let minimumSessionDurationSeconds: UInt
    public let minimumActionsBetweenAds: UInt
    public let maximumAdsPerSession: UInt?
    public let maximumAdsPerDay: UInt?

    public init(
        minimumIntervalSeconds: UInt = 120,
        minimumSessionDurationSeconds: UInt = 60,
        minimumActionsBetweenAds: UInt = 3,
        maximumAdsPerSession: UInt? = 10,
        maximumAdsPerDay: UInt? = nil
    ) {
        self.minimumIntervalSeconds = minimumIntervalSeconds
        self.minimumSessionDurationSeconds = minimumSessionDurationSeconds
        self.minimumActionsBetweenAds = minimumActionsBetweenAds
        self.maximumAdsPerSession = maximumAdsPerSession
        self.maximumAdsPerDay = maximumAdsPerDay
    }

    public static let unrestricted = AdFrequencyConfig(
        minimumIntervalSeconds: 0,
        minimumSessionDurationSeconds: 0,
        minimumActionsBetweenAds: 0,
        maximumAdsPerSession: nil
    )
}

public struct AdvertisingConfig: Sendable {
    public let strategy: AdStrategy
    public let interstitialAdID: String?
    public let rewardedAdID: String?
    public let mix: AdMixConfig
    public let interstitialFrequency: AdFrequencyConfig
    public let rewardedFrequency: AdFrequencyConfig
    public let interstitialPlacementRules: [String: AdFrequencyConfig]
    public let rewardedPlacementRules: [String: AdFrequencyConfig]

    public init(
        strategy: AdStrategy = .disabled,
        interstitialAdID: String? = nil,
        rewardedAdID: String? = nil,
        mix: AdMixConfig = .init(),
        interstitialFrequency: AdFrequencyConfig = .init(),
        rewardedFrequency: AdFrequencyConfig = .unrestricted,
        interstitialPlacementRules: [String: AdFrequencyConfig] = [:],
        rewardedPlacementRules: [String: AdFrequencyConfig] = [:]
    ) {
        self.strategy = strategy
        self.interstitialAdID = interstitialAdID
        self.rewardedAdID = rewardedAdID
        self.mix = mix
        self.interstitialFrequency = interstitialFrequency
        self.rewardedFrequency = rewardedFrequency
        self.interstitialPlacementRules = interstitialPlacementRules
        self.rewardedPlacementRules = rewardedPlacementRules
    }
}
