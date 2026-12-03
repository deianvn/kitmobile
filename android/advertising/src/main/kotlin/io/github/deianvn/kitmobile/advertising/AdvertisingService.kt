package io.github.deianvn.kitmobile.advertising

import android.app.Activity

enum class AdResult {
    DISPLAYED,
    UNAVAILABLE,
    NO_FOREGROUND,
    FREQUENCY_LIMITED,
    CONSENT_RESTRICTED,
    ALREADY_SHOWING,
    FAILED,
}

data class AdReward(val amount: Int, val type: String)

data class RewardedAdResult(val result: AdResult, val reward: AdReward? = null) {
    val rewardEarned: Boolean get() = reward != null
}

interface AdvertisingService {
    fun showInterstitial(placement: String = "default", onComplete: (AdResult) -> Unit)
    fun showRewarded(placement: String = "default", onComplete: (RewardedAdResult) -> Unit)
    fun isInterstitialAvailable(placement: String = "default"): Boolean
    fun isRewardedAvailable(placement: String = "default"): Boolean
    fun registerAction()
}

enum class AdFormat { INTERSTITIAL, REWARDED }

enum class AdProviderKind { COMMERCIAL, CROSS_PROMOTION }

/** Adapter contract. KitMobile calls these methods on the main thread. */
interface AdProvider {
    val kind: AdProviderKind
    fun isReady(format: AdFormat): Boolean
    fun present(activity: Activity, format: AdFormat, placement: String, callback: AdPresentationCallback)
}

interface AdPresentationCallback {
    /** Signal that full-screen content became visible. */
    fun onPresented()

    /** Signal the terminal outcome. Attach a reward only after the SDK confirms earning it. */
    fun onComplete(result: AdResult, reward: AdReward? = null)
}
