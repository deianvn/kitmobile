import Foundation

public struct CrossPromotionConfig: Sendable {
    public let catalogURL: URL?
    public let currentAppID: String?
    public let bundledCatalogAsset: String?
    public let cache: PromotionCacheConfig

    public init(
        catalogURL: URL? = nil,
        currentAppID: String? = nil,
        bundledCatalogAsset: String? = nil,
        cache: PromotionCacheConfig = .init()
    ) {
        self.catalogURL = catalogURL
        self.currentAppID = currentAppID
        self.bundledCatalogAsset = bundledCatalogAsset
        self.cache = cache
    }
}

public struct PromotionCacheConfig: Sendable {
    public let maximumCacheBytes: UInt
    public let maximumImageBytes: UInt
    public let maximumCatalogBytes: UInt
    public let maximumAgeSeconds: UInt

    public init(
        maximumCacheBytes: UInt = 32 * 1024 * 1024,
        maximumImageBytes: UInt = 4 * 1024 * 1024,
        maximumCatalogBytes: UInt = 512 * 1024,
        maximumAgeSeconds: UInt = 7 * 24 * 60 * 60
    ) {
        self.maximumCacheBytes = maximumCacheBytes
        self.maximumImageBytes = maximumImageBytes
        self.maximumCatalogBytes = maximumCatalogBytes
        self.maximumAgeSeconds = maximumAgeSeconds
    }
}
