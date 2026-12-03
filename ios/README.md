# KitMobile for iOS

The native Swift package targets iOS 15 or later and uses UIKit for foreground presentation. Add the `ios/` directory in Xcode with **Add Package Dependencies → Add Local**, and link the **KitMobile** product. Initialize on the main actor during application startup.

```swift
import KitMobile

KitMobile.initialize(config: KitMobileConfig())

KitMobile.analytics.log(event: "level_complete", parameters: ["level": 5])

KitMobile.ads.showInterstitial(placement: "level_complete") { result in
    // Resume the host application.
}

KitMobile.ads.showRewarded { result in
    if let reward = result.reward {
        // Grant the provider-confirmed reward.
    }
}

KitMobile.privacy.showOptions()
KitMobile.privacy.withdrawAnalyticsConsent()
```

All service and subscription operations run on the main actor. KitMobile resolves a UIKit presentation host in the foreground scene. Requests complete with an unavailable result if no provider is installed. Ads and privacy options share a presentation slot and report full-screen lifecycle events through `KitMobile.addFullScreenListener`.

Run the package's provider-independent tests on macOS.

```sh
swift test --package-path ios
```

See the [UIKit example](Example/README.md) for a Phase 1 integration. The live provider adapters and their host configuration arrive in later phases.
