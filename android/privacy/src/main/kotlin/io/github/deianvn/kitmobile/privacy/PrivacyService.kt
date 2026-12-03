package io.github.deianvn.kitmobile.privacy

import android.app.Activity

data class PrivacyConfig(val privacyPolicyUrl: String? = null)

enum class ConsentDecision { UNKNOWN, DENIED, GRANTED }

enum class AdRequestEligibility { UNKNOWN, RESTRICTED, ALLOWED }

enum class PrivacyOptionsAvailability { UNAVAILABLE, AVAILABLE, REQUIRED }

data class ConsentState(
    val analytics: ConsentDecision = ConsentDecision.UNKNOWN,
    val adRequests: AdRequestEligibility = AdRequestEligibility.UNKNOWN,
    val privacyOptions: PrivacyOptionsAvailability = PrivacyOptionsAvailability.UNAVAILABLE,
)

enum class PrivacyOptionsResult { DISPLAYED, UNAVAILABLE, ALREADY_SHOWING, FAILED }

interface PrivacyService {
    val consentState: ConsentState
    val isPrivacyOptionsRequired: Boolean
        get() = consentState.privacyOptions == PrivacyOptionsAvailability.REQUIRED

    fun showOptions(onComplete: (PrivacyOptionsResult) -> Unit = {})
    fun withdrawAnalyticsConsent()
}

/** Adapter contract. KitMobile calls these methods on the main thread. */
interface PrivacyProvider {
    fun start(onConsentChanged: (ConsentState) -> Unit)

    /** Called with a resumed activity. Implementations should deduplicate startup refreshes. */
    fun onForeground(activity: Activity) {}

    fun showOptions(activity: Activity, callback: PrivacyPresentationCallback)

    /** Persist the analytics opt-out and publish the resulting consent snapshot. */
    fun withdrawAnalyticsConsent()
}

interface PrivacyPresentationCallback {
    fun onPresented()
    fun onComplete(result: PrivacyOptionsResult)
}
