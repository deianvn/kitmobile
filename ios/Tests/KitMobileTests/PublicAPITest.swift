import KitMobile
import Testing

@MainActor
@Test
func facadeWorksOfflineAndInitializesOnce() {
    var diagnostics: [String] = []
    KitMobile.initialize(config: KitMobileConfig(logger: { _, message in diagnostics.append(message) }))
    KitMobile.initialize(config: KitMobileConfig(logger: { _, _ in Issue.record("Initialized twice") }))
    KitMobile.analytics.log(event: "level_complete")
    var results: [AdResult] = []
    KitMobile.ads.showInterstitial { results.append($0) }
    KitMobile.ads.showRewarded { results.append($0.result) }
    KitMobile.privacy.showOptions()
    let subscription = KitMobile.addFullScreenListener(PublicListener())
    subscription.cancel()

    #expect(diagnostics == ["KitMobile initialized"])
    #expect(results == [.unavailable, .unavailable])
    #expect(KitMobile.privacy.consentState == ConsentState())
}

@MainActor
private final class PublicListener: FullScreenContentListener {}
