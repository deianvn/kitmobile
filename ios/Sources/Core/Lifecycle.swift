#if canImport(UIKit)
import UIKit

package typealias PresentationHost = UIViewController
#else
// The service logic can be tested on a macOS development host.
package final class PresentationHost {
    package init() {}
}
#endif

public enum AppAudience: Sendable { case general, childDirected }
public enum FullScreenContent: Sendable { case interstitial, rewarded, privacy }

@MainActor
public protocol FullScreenContentListener: AnyObject {
    func onFullScreenContentStarted(_ content: FullScreenContent)
    func onFullScreenContentFinished(_ content: FullScreenContent)
}

public extension FullScreenContentListener {
    func onFullScreenContentStarted(_ content: FullScreenContent) {}
    func onFullScreenContentFinished(_ content: FullScreenContent) {}
}

@MainActor
public final class Subscription {
    private var cancellation: (() -> Void)?

    package init(_ cancellation: @escaping () -> Void) {
        self.cancellation = cancellation
    }

    public func cancel() {
        let cancel = cancellation
        cancellation = nil
        cancel?()
    }
}

public enum LogLevel: Sendable { case debug, warning }
public typealias KitMobileLogger = @MainActor (LogLevel, String) -> Void
