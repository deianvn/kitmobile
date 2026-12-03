import KitMobileAdvertising
import KitMobileAnalytics
import KitMobileCore
import KitMobileCrossPromotion
import KitMobilePrivacy

public struct KitMobileConfig {
    public let analytics: AnalyticsConfig
    public let advertising: AdvertisingConfig
    public let crossPromotion: CrossPromotionConfig
    public let privacy: PrivacyConfig
    public let audience: AppAudience
    public let logger: KitMobileLogger?

    public init(
        analytics: AnalyticsConfig = .init(),
        advertising: AdvertisingConfig = .init(),
        crossPromotion: CrossPromotionConfig = .init(),
        privacy: PrivacyConfig = .init(),
        audience: AppAudience = .general,
        logger: KitMobileLogger? = nil
    ) {
        self.analytics = analytics
        self.advertising = advertising
        self.crossPromotion = crossPromotion
        self.privacy = privacy
        self.audience = audience
        self.logger = logger
    }
}

@MainActor
public enum KitMobile {
    private static let fullScreen = FullScreenCoordinator()
    private static let foreground = ForegroundPresenter()
    private static let defaults = Runtime(config: .init(), fullScreen: fullScreen, currentHost: { nil })
    private static var runtime: Runtime?

    public static func initialize(config: KitMobileConfig = .init()) {
        guard runtime == nil else { return }
        let instance = Runtime(config: config, fullScreen: fullScreen, currentHost: { foreground.current })
        runtime = instance
        instance.start()
        foreground.start { [weak instance] host in instance?.privacy.onForeground(host) }
    }

    public static var analytics: any AnalyticsService { (runtime ?? defaults).analytics }
    public static var ads: any AdvertisingService { (runtime ?? defaults).ads }
    public static var privacy: any PrivacyService { (runtime ?? defaults).privacy }

    public static func addFullScreenListener(_ listener: any FullScreenContentListener) -> Subscription {
        fullScreen.addListener(listener)
    }
}
