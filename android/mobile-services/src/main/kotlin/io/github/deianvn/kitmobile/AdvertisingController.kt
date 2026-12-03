package io.github.deianvn.kitmobile

import android.app.Activity
import io.github.deianvn.kitmobile.advertising.AdFormat
import io.github.deianvn.kitmobile.advertising.AdPresentationCallback
import io.github.deianvn.kitmobile.advertising.AdProvider
import io.github.deianvn.kitmobile.advertising.AdProviderKind
import io.github.deianvn.kitmobile.advertising.AdResult
import io.github.deianvn.kitmobile.advertising.AdReward
import io.github.deianvn.kitmobile.advertising.AdvertisingService
import io.github.deianvn.kitmobile.advertising.RewardedAdResult
import io.github.deianvn.kitmobile.core.FullScreenContent
import io.github.deianvn.kitmobile.privacy.AdRequestEligibility

internal class AdvertisingController(
    private val main: MainThread,
    private val currentActivity: () -> Activity?,
    private val fullScreen: FullScreenCoordinator,
    private val adEligibility: () -> AdRequestEligibility,
    private val diagnostics: Diagnostics,
    private val providerFor: (AdFormat) -> AdProvider? = { null },
) : AdvertisingService {
    override fun showInterstitial(placement: String, onComplete: (AdResult) -> Unit) =
        show(AdFormat.INTERSTITIAL, placement) { onComplete(it.result) }

    override fun showRewarded(placement: String, onComplete: (RewardedAdResult) -> Unit) =
        show(AdFormat.REWARDED, placement, onComplete)

    override fun isInterstitialAvailable(placement: String): Boolean = isAvailable(AdFormat.INTERSTITIAL)
    override fun isRewardedAvailable(placement: String): Boolean = isAvailable(AdFormat.REWARDED)
    override fun registerAction() = Unit

    private fun isAvailable(format: AdFormat): Boolean {
        if (!main.isCurrent || fullScreen.isBusy || currentActivity() == null) return false
        val provider = providerFor(format) ?: return false
        return restriction(provider, format) == null && isReady(provider, format)
    }

    private fun restriction(provider: AdProvider, format: AdFormat): AdResult? = when {
        provider.kind == AdProviderKind.CROSS_PROMOTION && format == AdFormat.REWARDED -> AdResult.UNAVAILABLE
        provider.kind == AdProviderKind.COMMERCIAL && adEligibility() != AdRequestEligibility.ALLOWED ->
            AdResult.CONSENT_RESTRICTED
        else -> null
    }

    private fun isReady(provider: AdProvider, format: AdFormat): Boolean {
        var ready = false
        diagnostics.attempt("Ad availability check failed") { ready = provider.isReady(format) }
        return ready
    }

    private fun show(format: AdFormat, placement: String, onComplete: (RewardedAdResult) -> Unit) = main.dispatch {
        val provider = providerFor(format)
        val activity = currentActivity()
        val blocked = when {
            fullScreen.isBusy -> AdResult.ALREADY_SHOWING
            provider == null -> AdResult.UNAVAILABLE
            activity == null -> AdResult.NO_FOREGROUND
            else -> restriction(provider, format) ?: AdResult.UNAVAILABLE.takeUnless { isReady(provider, format) }
        }
        if (blocked != null || provider == null || activity == null) {
            onComplete(RewardedAdResult(blocked ?: AdResult.UNAVAILABLE))
            return@dispatch
        }

        val content = when (format) {
            AdFormat.INTERSTITIAL -> FullScreenContent.INTERSTITIAL
            AdFormat.REWARDED -> FullScreenContent.REWARDED
        }
        val presentation = fullScreen.reserve(content)
        if (presentation == null) {
            onComplete(RewardedAdResult(AdResult.ALREADY_SHOWING))
            return@dispatch
        }

        val callback = object : AdPresentationCallback {
            override fun onPresented() = main.dispatch { presentation.presented() }

            override fun onComplete(result: AdResult, reward: AdReward?) = main.dispatch {
                presentation.complete {
                    val status = if (result == AdResult.DISPLAYED && !presentation.wasPresented) AdResult.FAILED else result
                    val earned = reward.takeIf { format == AdFormat.REWARDED && presentation.wasPresented }
                    onComplete(RewardedAdResult(status, earned))
                }
            }
        }
        if (!diagnostics.attempt("Ad presentation failed") { provider.present(activity, format, placement, callback) }) {
            callback.onComplete(AdResult.FAILED)
        }
    }
}
