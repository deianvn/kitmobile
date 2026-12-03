package io.github.deianvn.kitmobile

import android.app.Activity
import io.github.deianvn.kitmobile.advertising.AdFormat
import io.github.deianvn.kitmobile.advertising.AdPresentationCallback
import io.github.deianvn.kitmobile.advertising.AdProvider
import io.github.deianvn.kitmobile.advertising.AdProviderKind
import io.github.deianvn.kitmobile.analytics.AnalyticsProvider
import io.github.deianvn.kitmobile.privacy.ConsentDecision
import io.github.deianvn.kitmobile.privacy.ConsentState
import io.github.deianvn.kitmobile.privacy.PrivacyPresentationCallback
import io.github.deianvn.kitmobile.privacy.PrivacyProvider

internal class FakeAnalyticsProvider : AnalyticsProvider {
    val consentUpdates = mutableListOf<Boolean>()
    val events = mutableListOf<String>()
    var failConsentUpdate = false

    override fun setAnalyticsConsent(granted: Boolean) {
        check(!failConsentUpdate)
        consentUpdates.add(granted)
    }

    override fun log(event: String, parameters: Map<String, Any>) {
        events.add(event)
    }

    override fun setUserProperty(name: String, value: String?) {
        events.add(name)
    }

    override fun logScreen(name: String, screenClass: String?) {
        events.add(name)
    }
}

internal class FakePrivacyProvider(private var snapshot: ConsentState = ConsentState()) : PrivacyProvider {
    private lateinit var consentListener: (ConsentState) -> Unit
    var callback: PrivacyPresentationCallback? = null
        private set

    override fun start(onConsentChanged: (ConsentState) -> Unit) {
        consentListener = onConsentChanged
        consentListener(snapshot)
    }

    fun publish(consent: ConsentState) {
        snapshot = consent
        consentListener(consent)
    }

    override fun showOptions(activity: Activity, callback: PrivacyPresentationCallback) {
        this.callback = callback
    }

    override fun withdrawAnalyticsConsent() = publish(snapshot.copy(analytics = ConsentDecision.DENIED))
}

internal class FakeAdProvider(
    override val kind: AdProviderKind = AdProviderKind.COMMERCIAL,
) : AdProvider {
    var ready = true
    var failPresentation = false
    var callback: AdPresentationCallback? = null
        private set
    var presentations = 0
        private set

    override fun isReady(format: AdFormat): Boolean = ready

    override fun present(activity: Activity, format: AdFormat, placement: String, callback: AdPresentationCallback) {
        check(!failPresentation)
        presentations++
        this.callback = callback
    }
}
