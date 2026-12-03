package io.github.deianvn.kitmobile

import android.app.Application
import io.github.deianvn.kitmobile.advertising.AdvertisingService
import io.github.deianvn.kitmobile.analytics.AnalyticsService
import io.github.deianvn.kitmobile.core.FullScreenContentListener
import io.github.deianvn.kitmobile.core.Subscription
import io.github.deianvn.kitmobile.privacy.PrivacyService

object KitMobile {
    private val main by lazy { AndroidMainThread() }
    private val fullScreen = FullScreenCoordinator {
        runtime?.diagnostics?.warning("Full-screen listener failed")
    }
    private val defaults by lazy { KitMobileRuntime(KitMobileConfig(), main, fullScreen) }

    @Volatile
    private var runtime: KitMobileRuntime? = null

    /** Call from Application.onCreate to observe the first foreground activity. */
    fun initialize(application: Application, config: KitMobileConfig = KitMobileConfig()) {
        main.dispatch {
            if (runtime != null) return@dispatch
            val instance = KitMobileRuntime(config, main, fullScreen)
            instance.attach(application)
            runtime = instance
            instance.start()
        }
    }

    val analytics: AnalyticsService get() = (runtime ?: defaults).analytics
    val ads: AdvertisingService get() = (runtime ?: defaults).ads
    val privacy: PrivacyService get() = (runtime ?: defaults).privacy

    fun addFullScreenListener(listener: FullScreenContentListener): Subscription =
        fullScreen.addListener(listener)
}
