package io.github.deianvn.kitmobile

import android.app.Activity
import io.github.deianvn.kitmobile.core.FullScreenContent
import io.github.deianvn.kitmobile.privacy.ConsentDecision
import io.github.deianvn.kitmobile.privacy.ConsentState
import io.github.deianvn.kitmobile.privacy.PrivacyOptionsAvailability
import io.github.deianvn.kitmobile.privacy.PrivacyOptionsResult
import io.github.deianvn.kitmobile.privacy.PrivacyPresentationCallback
import io.github.deianvn.kitmobile.privacy.PrivacyProvider
import io.github.deianvn.kitmobile.privacy.PrivacyService

internal class PrivacyController(
    private val main: MainThread,
    private val currentActivity: () -> Activity?,
    private val fullScreen: FullScreenCoordinator,
    private val provider: PrivacyProvider?,
    private val diagnostics: Diagnostics,
    private val onConsentChanged: (ConsentState) -> Unit,
) : PrivacyService {
    @Volatile
    override var consentState = ConsentState()
        private set

    fun start() {
        diagnostics.attempt("Privacy initialization failed") {
            provider?.start { snapshot -> main.dispatch { updateConsent(snapshot) } }
        }
    }

    fun onForeground(activity: Activity) {
        diagnostics.attempt("Privacy foreground update failed") { provider?.onForeground(activity) }
    }

    override fun withdrawAnalyticsConsent() = main.dispatch {
        updateConsent(consentState.copy(analytics = ConsentDecision.DENIED))
        diagnostics.attempt("Privacy withdrawal failed") { provider?.withdrawAnalyticsConsent() }
    }

    private fun updateConsent(snapshot: ConsentState) {
        consentState = snapshot
        onConsentChanged(snapshot)
        diagnostics.debug("Consent state updated")
    }

    override fun showOptions(onComplete: (PrivacyOptionsResult) -> Unit) = main.dispatch {
        val activity = currentActivity()
        if (activity == null || provider == null ||
            consentState.privacyOptions == PrivacyOptionsAvailability.UNAVAILABLE
        ) {
            onComplete(PrivacyOptionsResult.UNAVAILABLE)
            return@dispatch
        }
        val presentation = fullScreen.reserve(FullScreenContent.PRIVACY)
        if (presentation == null) {
            onComplete(PrivacyOptionsResult.ALREADY_SHOWING)
            return@dispatch
        }

        val callback = object : PrivacyPresentationCallback {
            override fun onPresented() = main.dispatch { presentation.presented() }

            override fun onComplete(result: PrivacyOptionsResult) = main.dispatch {
                presentation.complete {
                    onComplete(if (result == PrivacyOptionsResult.DISPLAYED && !presentation.wasPresented) {
                        PrivacyOptionsResult.FAILED
                    } else {
                        result
                    })
                }
            }
        }
        if (!diagnostics.attempt("Privacy options presentation failed") { provider.showOptions(activity, callback) }) {
            callback.onComplete(PrivacyOptionsResult.FAILED)
        }
    }
}
