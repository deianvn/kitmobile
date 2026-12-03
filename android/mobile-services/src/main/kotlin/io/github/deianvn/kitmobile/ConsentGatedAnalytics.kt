package io.github.deianvn.kitmobile

import io.github.deianvn.kitmobile.analytics.AnalyticsProvider
import io.github.deianvn.kitmobile.analytics.AnalyticsService

internal class ConsentGatedAnalytics(
    private val main: MainThread,
    private val provider: AnalyticsProvider?,
    private val diagnostics: Diagnostics,
) : AnalyticsService {
    @Volatile
    private var consentToken: Any? = null
    private var appliedConsent: Boolean? = null

    fun updateConsent(granted: Boolean) {
        if (provider == null || appliedConsent == granted) return
        consentToken = null
        val applied = diagnostics.attempt("Analytics consent update failed") {
            provider.setAnalyticsConsent(granted)
        }
        appliedConsent = if (applied) granted else null
        if (applied && granted) consentToken = Any()
    }

    override fun log(event: String, parameters: Map<String, Any>) {
        val token = consentToken ?: return
        val snapshot = parameters.toMap()
        send(token) { it.log(event, snapshot) }
    }

    override fun setUserProperty(name: String, value: String?) {
        send(consentToken ?: return) { it.setUserProperty(name, value) }
    }

    override fun logScreen(name: String, screenClass: String?) {
        send(consentToken ?: return) { it.logScreen(name, screenClass) }
    }

    private fun send(token: Any, event: (AnalyticsProvider) -> Unit) {
        val adapter = provider ?: return
        main.dispatch {
            if (consentToken === token) diagnostics.attempt("Analytics call failed") { event(adapter) }
        }
    }
}
