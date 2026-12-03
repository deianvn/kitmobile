package io.github.deianvn.kitmobile

import android.app.Application
import android.app.Application.ActivityLifecycleCallbacks
import io.github.deianvn.kitmobile.advertising.AdResult
import io.github.deianvn.kitmobile.privacy.ConsentState
import org.junit.Assert.assertEquals
import org.junit.Test

class KitMobileTest {
    @Test
    fun initializesOnceAndCompletesOfflineWithoutProviders() {
        var registrations = 0
        val application = object : Application() {
            override fun registerActivityLifecycleCallbacks(callback: ActivityLifecycleCallbacks) {
                registrations++
            }
        }
        val results = mutableListOf<AdResult>()

        KitMobile.ads.showInterstitial { results.add(it) }
        KitMobile.initialize(application)
        KitMobile.initialize(application, KitMobileConfig(logger = { _, _ -> error("Startup repeated") }))
        KitMobile.ads.showInterstitial { results.add(it) }

        assertEquals(1, registrations)
        assertEquals(ConsentState(), KitMobile.privacy.consentState)
        assertEquals(listOf(AdResult.UNAVAILABLE, AdResult.UNAVAILABLE), results)
    }
}
