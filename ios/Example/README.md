# UIKit example

This startup code can be used in a UIKit app that links the local KitMobile Swift package. The app delegate initializes KitMobile, and a view controller can request service operations after its scene is active.

```swift
import KitMobile
import UIKit

@main
final class AppDelegate: UIResponder, UIApplicationDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        KitMobile.initialize()
        return true
    }
}

final class ExampleViewController: UIViewController {
    @IBAction func requestInterstitial(_ sender: UIButton) {
        KitMobile.ads.showInterstitial(placement: "example") { result in
            sender.setTitle("Interstitial · \(result)", for: .normal)
        }
    }

    @IBAction func showPrivacyOptions(_ sender: UIButton) {
        KitMobile.privacy.showOptions { result in
            sender.setTitle("Privacy options · \(result)", for: .normal)
        }
    }
}
```

Use a UIKit scene with `ExampleViewController` as its custom view controller and connect the two actions to buttons. Both requests should report that the relevant service is unavailable in Phase 1.
