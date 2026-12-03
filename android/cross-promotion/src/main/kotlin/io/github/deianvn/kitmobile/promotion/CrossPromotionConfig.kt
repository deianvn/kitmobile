package io.github.deianvn.kitmobile.promotion

data class CrossPromotionConfig(
    val catalogUrl: String? = null,
    val currentAppId: String? = null,
    val bundledCatalogAsset: String? = null,
    val cache: PromotionCacheConfig = PromotionCacheConfig(),
)

data class PromotionCacheConfig(
    val maximumCacheBytes: Long = 32L * 1024 * 1024,
    val maximumImageBytes: Long = 4L * 1024 * 1024,
    val maximumCatalogBytes: Long = 512L * 1024,
    val maximumAgeSeconds: Long = 7L * 24 * 60 * 60,
) {
    init {
        require(maximumCacheBytes > 0 && maximumAgeSeconds > 0)
        require(maximumImageBytes in 1..maximumCacheBytes)
        require(maximumCatalogBytes in 1..maximumCacheBytes)
    }
}
