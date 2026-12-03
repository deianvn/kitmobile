package io.github.deianvn.kitmobile

import android.app.Activity
import io.github.deianvn.kitmobile.analytics.AnalyticsConfig
import io.github.deianvn.kitmobile.core.AppAudience
import io.github.deianvn.kitmobile.privacy.AdRequestEligibility
import io.github.deianvn.kitmobile.privacy.ConsentDecision
import io.github.deianvn.kitmobile.privacy.ConsentState
import org.junit.Assert.assertEquals
import org.junit.Test

class ConsentTest {
    @Test
    fun advertisingPermissionDoesNotGrantAnalyticsConsent() {
        val firebase = FakeAnalyticsProvider()
        val privacy = FakePrivacyProvider(ConsentState(adRequests = AdRequestEligibility.ALLOWED))
        val runtime = KitMobileRuntime(
            KitMobileConfig(analytics = AnalyticsConfig(enabled = true)),
            TestMainThread(), FullScreenCoordinator(), firebase, privacy,
        )
        runtime.start()

        runtime.analytics.log("before_consent")
        runtime.analytics.setUserProperty("before_consent", "value")
        runtime.analytics.logScreen("before_consent")
        privacy.publish(ConsentState(analytics = ConsentDecision.GRANTED))
        runtime.analytics.log("after_consent")
        runtime.privacy.withdrawAnalyticsConsent()
        runtime.analytics.log("after_withdrawal")

        assertEquals(listOf(false, true, false), firebase.consentUpdates)
        assertEquals(listOf("after_consent"), firebase.events)
        assertEquals(ConsentDecision.DENIED, runtime.privacy.consentState.analytics)
    }

    @Test
    fun dropsQueuedEventsAcrossConsentChanges() {
        val main = TestMainThread()
        val provider = FakeAnalyticsProvider()
        val analytics = ConsentGatedAnalytics(main, provider, Diagnostics(null))
        analytics.updateConsent(true)
        main.isCurrent = false
        analytics.log("queued")
        main.isCurrent = true
        analytics.updateConsent(false)
        analytics.updateConsent(true)
        main.runQueued()
        analytics.log("current")

        assertEquals(listOf("current"), provider.events)
    }

    @Test
    fun keepsAnalyticsBlockedIfAdapterCannotApplyConsent() {
        val provider = FakeAnalyticsProvider().apply { failConsentUpdate = true }
        val analytics = ConsentGatedAnalytics(TestMainThread(), provider, Diagnostics(null))
        analytics.updateConsent(true)
        analytics.log("level_complete")

        assertEquals(emptyList<String>(), provider.events)
    }

    @Test
    fun childAudienceSuppressesThirdPartyAnalytics() {
        val analytics = FakeAnalyticsProvider()
        val privacy = FakePrivacyProvider(ConsentState(analytics = ConsentDecision.GRANTED))
        val runtime = KitMobileRuntime(
            KitMobileConfig(analytics = AnalyticsConfig(true), audience = AppAudience.CHILD_DIRECTED),
            TestMainThread(), FullScreenCoordinator(), analytics, privacy,
        )
        runtime.start()
        runtime.analytics.log("level_complete")

        assertEquals(emptyList<String>(), analytics.events)
        assertEquals(emptyList<Boolean>(), analytics.consentUpdates)
    }

    @Test
    fun tracksMostRecentlyResumedValidHost() {
        val first = Activity()
        val second = Activity()
        var secondValid = true
        val hosts = ResumedHosts<Activity> { it !== second || secondValid }

        assertEquals(null, hosts.current)
        hosts.resume(first)
        hosts.resume(second)
        assertEquals(second, hosts.current)
        secondValid = false
        assertEquals(first, hosts.current)
        hosts.remove(first)
        assertEquals(null, hosts.current)
    }
}
