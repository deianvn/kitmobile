package io.github.deianvn.kitmobile

import android.app.Activity
import io.github.deianvn.kitmobile.advertising.AdProviderKind
import io.github.deianvn.kitmobile.advertising.AdResult
import io.github.deianvn.kitmobile.advertising.AdReward
import io.github.deianvn.kitmobile.advertising.RewardedAdResult
import io.github.deianvn.kitmobile.core.FullScreenContent
import io.github.deianvn.kitmobile.core.FullScreenContentListener
import io.github.deianvn.kitmobile.privacy.AdRequestEligibility
import io.github.deianvn.kitmobile.privacy.ConsentState
import io.github.deianvn.kitmobile.privacy.PrivacyOptionsAvailability
import io.github.deianvn.kitmobile.privacy.PrivacyOptionsResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PresentationTest {
    private val main = TestMainThread()
    private var activity: Activity? = Activity()
    private val coordinator = FullScreenCoordinator()
    private var eligibility = AdRequestEligibility.ALLOWED

    private fun ads(provider: FakeAdProvider) =
        AdvertisingController(main, { activity }, coordinator, { eligibility }, Diagnostics(null)) { provider }

    @Test
    fun duplicateProviderCallbacksDoNotRepeatLifecycleOrCompletion() {
        val provider = FakeAdProvider()
        val ads = ads(provider)
        val events = mutableListOf<String>()
        val registration = coordinator.addListener(object : FullScreenContentListener {
            override fun onFullScreenContentStarted(content: FullScreenContent) { events.add("start-$content") }
            override fun onFullScreenContentFinished(content: FullScreenContent) { events.add("finish-$content") }
        })

        ads.showInterstitial { events.add("result-$it") }
        val callback = checkNotNull(provider.callback)
        callback.onPresented()
        callback.onPresented()
        callback.onComplete(AdResult.DISPLAYED)
        callback.onComplete(AdResult.FAILED)
        callback.onPresented()
        registration.cancel()

        assertEquals(listOf("start-INTERSTITIAL", "finish-INTERSTITIAL", "result-DISPLAYED"), events)
        assertTrue(ads.isInterstitialAvailable())
    }

    @Test
    fun synchronousDismissalDuringStartFinishesAfterAllStartListeners() {
        val presentation = checkNotNull(coordinator.reserve(FullScreenContent.PRIVACY))
        val events = mutableListOf<String>()
        coordinator.addListener(object : FullScreenContentListener {
            override fun onFullScreenContentStarted(content: FullScreenContent) {
                presentation.complete { events.add("complete") }
            }
        })
        coordinator.addListener(object : FullScreenContentListener {
            override fun onFullScreenContentStarted(content: FullScreenContent) { events.add("start") }
            override fun onFullScreenContentFinished(content: FullScreenContent) { events.add("finish") }
        })

        presentation.presented()

        assertEquals(listOf("start", "finish", "complete"), events)
        assertFalse(coordinator.isBusy)
    }

    @Test
    fun queuedRequestsShareOneFullScreenSlotWithPrivacy() {
        val provider = FakeAdProvider()
        val ads = ads(provider)
        val privacyProvider = FakePrivacyProvider(ConsentState(privacyOptions = PrivacyOptionsAvailability.REQUIRED))
        val privacy = PrivacyController(main, { activity }, coordinator, privacyProvider, Diagnostics(null)) {}
        val adResults = mutableListOf<AdResult>()
        val privacyResults = mutableListOf<PrivacyOptionsResult>()
        privacy.start()

        main.isCurrent = false
        ads.showInterstitial { adResults.add(it) }
        ads.showRewarded { adResults.add(it.result) }
        privacy.showOptions { privacyResults.add(it) }
        assertTrue(adResults.isEmpty())
        main.isCurrent = true
        main.runQueued()

        assertEquals(1, provider.presentations)
        assertEquals(listOf(AdResult.ALREADY_SHOWING), adResults)
        assertEquals(listOf(PrivacyOptionsResult.ALREADY_SHOWING), privacyResults)
        checkNotNull(provider.callback).onComplete(AdResult.FAILED)
        privacy.showOptions { privacyResults.add(it) }
        ads.showInterstitial { adResults.add(it) }
        checkNotNull(privacyProvider.callback).apply {
            onPresented()
            onComplete(PrivacyOptionsResult.DISPLAYED)
            onComplete(PrivacyOptionsResult.FAILED)
        }
        assertEquals(listOf(AdResult.ALREADY_SHOWING, AdResult.FAILED, AdResult.ALREADY_SHOWING), adResults)
        assertEquals(listOf(PrivacyOptionsResult.ALREADY_SHOWING, PrivacyOptionsResult.DISPLAYED), privacyResults)
    }

    @Test
    fun rewardRequiresExplicitProviderSignal() {
        val provider = FakeAdProvider()
        val ads = ads(provider)
        val results = mutableListOf<RewardedAdResult>()
        val reward = AdReward(1, "coin")
        ads.showRewarded { results.add(it) }
        checkNotNull(provider.callback).apply {
            onPresented()
            onComplete(AdResult.DISPLAYED)
        }
        ads.showRewarded { results.add(it) }
        checkNotNull(provider.callback).apply {
            onPresented()
            onComplete(AdResult.DISPLAYED, reward)
        }

        assertFalse(results[0].rewardEarned)
        assertTrue(results[1].rewardEarned)
        assertEquals(reward, results[1].reward)
    }

    @Test
    fun refusesUnavailableIneligibleAndFailedPresentations() {
        val provider = FakeAdProvider()
        val ads = ads(provider)
        val results = mutableListOf<AdResult>()

        eligibility = AdRequestEligibility.RESTRICTED
        ads.showInterstitial { results.add(it) }
        eligibility = AdRequestEligibility.ALLOWED
        provider.ready = false
        ads.showInterstitial { results.add(it) }
        provider.ready = true
        provider.failPresentation = true
        ads.showInterstitial { results.add(it) }
        activity = null
        ads.showInterstitial { results.add(it) }

        assertEquals(
            listOf(AdResult.CONSENT_RESTRICTED, AdResult.UNAVAILABLE, AdResult.FAILED, AdResult.NO_FOREGROUND),
            results,
        )
        assertFalse(coordinator.isBusy)
    }

    @Test
    fun promotionIsIndependentOfCommercialConsentAndCannotGrantRewards() {
        val provider = FakeAdProvider(AdProviderKind.CROSS_PROMOTION)
        val ads = ads(provider)
        eligibility = AdRequestEligibility.RESTRICTED

        assertTrue(ads.isInterstitialAvailable())
        assertFalse(ads.isRewardedAvailable())
        val results = mutableListOf<RewardedAdResult>()
        ads.showRewarded { results.add(it) }
        assertEquals(listOf(RewardedAdResult(AdResult.UNAVAILABLE)), results)
        assertEquals(0, provider.presentations)
    }
}
