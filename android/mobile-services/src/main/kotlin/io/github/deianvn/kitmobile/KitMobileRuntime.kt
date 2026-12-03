package io.github.deianvn.kitmobile

import android.app.Application
import io.github.deianvn.kitmobile.advertising.AdFormat
import io.github.deianvn.kitmobile.advertising.AdProvider
import io.github.deianvn.kitmobile.advertising.AdStrategy
import io.github.deianvn.kitmobile.analytics.AnalyticsProvider
import io.github.deianvn.kitmobile.core.AppAudience
import io.github.deianvn.kitmobile.privacy.AdRequestEligibility
import io.github.deianvn.kitmobile.privacy.ConsentDecision
import io.github.deianvn.kitmobile.privacy.PrivacyProvider

internal class KitMobileRuntime(
    config: KitMobileConfig,
    main: MainThread,
    fullScreen: FullScreenCoordinator,
    analyticsProvider: AnalyticsProvider? = null,
    privacyProvider: PrivacyProvider? = null,
    providerFor: (AdFormat) -> AdProvider? = { null },
) {
    val diagnostics = Diagnostics(config.logger)
    private val isGeneralAudience = config.audience == AppAudience.GENERAL

    val analytics = ConsentGatedAnalytics(
        main,
        analyticsProvider.takeIf { config.analytics.enabled && isGeneralAudience },
        diagnostics,
    )
    private val activityTracker: ForegroundActivityTracker by lazy {
        ForegroundActivityTracker(privacy::onForeground)
    }

    val privacy = PrivacyController(
        main, { activityTracker.current }, fullScreen, privacyProvider, diagnostics,
    ) { snapshot -> analytics.updateConsent(snapshot.analytics == ConsentDecision.GRANTED) }

    val ads = AdvertisingController(
        main,
        { activityTracker.current },
        fullScreen,
        { if (isGeneralAudience) privacy.consentState.adRequests else AdRequestEligibility.RESTRICTED },
        diagnostics,
        providerFor.takeIf { isGeneralAudience && config.advertising.strategy != AdStrategy.DISABLED } ?: { null },
    )

    fun attach(application: Application) {
        application.registerActivityLifecycleCallbacks(activityTracker)
    }

    fun start() {
        analytics.updateConsent(false)
        privacy.start()
        diagnostics.debug("KitMobile initialized")
    }
}
