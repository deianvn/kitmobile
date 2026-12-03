// swift-tools-version: 6.0
import PackageDescription

let package = Package(
    name: "KitMobile",
    platforms: [.iOS(.v15)],
    products: [.library(name: "KitMobile", targets: ["KitMobile"])],
    targets: [
        .target(name: "KitMobileCore", path: "Sources/Core"),
        .target(name: "KitMobilePrivacy", dependencies: ["KitMobileCore"], path: "Sources/Privacy"),
        .target(name: "KitMobileAnalytics", path: "Sources/Analytics"),
        .target(name: "KitMobileAdvertising", dependencies: ["KitMobileCore"], path: "Sources/Advertising"),
        .target(name: "KitMobileCrossPromotion", path: "Sources/CrossPromotion"),
        .target(name: "KitMobile", dependencies: [
            "KitMobileCore", "KitMobilePrivacy", "KitMobileAnalytics",
            "KitMobileAdvertising", "KitMobileCrossPromotion",
        ], path: "Sources/MobileServices"),
        .testTarget(name: "KitMobileTests", dependencies: [
            "KitMobile", "KitMobileCore", "KitMobilePrivacy", "KitMobileAnalytics", "KitMobileAdvertising",
        ]),
    ]
)
