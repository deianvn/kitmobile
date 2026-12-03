package io.github.deianvn.kitmobile

import io.github.deianvn.kitmobile.advertising.AdvertisingConfig
import io.github.deianvn.kitmobile.analytics.AnalyticsConfig
import io.github.deianvn.kitmobile.core.AppAudience
import io.github.deianvn.kitmobile.core.KitMobileLogger
import io.github.deianvn.kitmobile.privacy.PrivacyConfig
import io.github.deianvn.kitmobile.promotion.CrossPromotionConfig

data class KitMobileConfig(
    val analytics: AnalyticsConfig = AnalyticsConfig(),
    val advertising: AdvertisingConfig = AdvertisingConfig(),
    val crossPromotion: CrossPromotionConfig = CrossPromotionConfig(),
    val privacy: PrivacyConfig = PrivacyConfig(),
    val audience: AppAudience = AppAudience.GENERAL,
    val logger: KitMobileLogger? = null,
)
