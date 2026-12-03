import KitMobileCore

#if canImport(UIKit)
import UIKit

@MainActor
final class ForegroundPresenter: NSObject {
    private var onForeground: ((PresentationHost) -> Void)?

    var current: PresentationHost? {
        let windows = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .filter { $0.activationState == .foregroundActive }
            .flatMap(\.windows)
            .filter { $0.isKeyWindow && !$0.isHidden }
        guard windows.count == 1, let window = windows.first, var host = window.rootViewController else {
            return nil
        }

        while let presented = host.presentedViewController {
            host = presented
        }

        guard host.viewIfLoaded?.window === window, !host.isBeingDismissed, !host.isBeingPresented else {
            return nil
        }
        return host
    }

    func start(onForeground: @escaping (PresentationHost) -> Void) {
        self.onForeground = onForeground
        let notifications = [
            UIApplication.didBecomeActiveNotification, UIScene.didActivateNotification, UIWindow.didBecomeKeyNotification,
        ]
        for notification in notifications {
            NotificationCenter.default.addObserver(
                self, selector: #selector(foregroundDidChange(_:)), name: notification, object: nil
            )
        }
        refresh()
    }

    @objc private func foregroundDidChange(_ notification: Notification) {
        refresh()
    }

    private func refresh() {
        if let current { onForeground?(current) }
    }
}
#else
@MainActor
final class ForegroundPresenter {
    var current: PresentationHost? { nil }
    func start(onForeground: @escaping (PresentationHost) -> Void) {}
}
#endif
