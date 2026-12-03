package io.github.deianvn.kitmobile.advertising

enum class AdStrategy {
    DISABLED,
    ADMOB_ONLY,
    CROSS_PROMOTION_ONLY,
    ADMOB_WITH_CROSS_PROMOTION_FALLBACK,
    CROSS_PROMOTION_WITH_ADMOB_FALLBACK,
    MIXED,
}

data class AdMixConfig(
    val admobWeight: Int = 30,
    val crossPromotionWeight: Int = 70,
) {
    init {
        require(admobWeight >= 0 && crossPromotionWeight >= 0)
        require(admobWeight > 0 || crossPromotionWeight > 0)
    }
}

data class AdFrequencyConfig(
    val minimumIntervalSeconds: Long = 120,
    val minimumSessionDurationSeconds: Long = 60,
    val minimumActionsBetweenAds: Int = 3,
    val maximumAdsPerSession: Int? = 10,
    val maximumAdsPerDay: Int? = null,
) {
    init {
        require(minimumIntervalSeconds >= 0 && minimumSessionDurationSeconds >= 0)
        require(minimumActionsBetweenAds >= 0)
        require(maximumAdsPerSession == null || maximumAdsPerSession >= 0)
        require(maximumAdsPerDay == null || maximumAdsPerDay >= 0)
    }
}

data class AdvertisingConfig(
    val strategy: AdStrategy = AdStrategy.DISABLED,
    val interstitialAdId: String? = null,
    val rewardedAdId: String? = null,
    val mix: AdMixConfig = AdMixConfig(),
    val interstitialFrequency: AdFrequencyConfig = AdFrequencyConfig(),
    val rewardedFrequency: AdFrequencyConfig = AdFrequencyConfig(
        minimumIntervalSeconds = 0,
        minimumSessionDurationSeconds = 0,
        minimumActionsBetweenAds = 0,
        maximumAdsPerSession = null,
    ),
    val interstitialPlacementRules: Map<String, AdFrequencyConfig> = emptyMap(),
    val rewardedPlacementRules: Map<String, AdFrequencyConfig> = emptyMap(),
)
