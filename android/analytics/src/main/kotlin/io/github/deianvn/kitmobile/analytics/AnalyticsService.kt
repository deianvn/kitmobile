package io.github.deianvn.kitmobile.analytics

data class AnalyticsConfig(val enabled: Boolean = false)

interface AnalyticsService {
    fun log(event: String, parameters: Map<String, Any> = emptyMap())
    fun setUserProperty(name: String, value: String?)
    fun logScreen(name: String, screenClass: String? = null)
}

/** Adapter contract. Only the service calls an adapter. */
interface AnalyticsProvider : AnalyticsService {
    fun setAnalyticsConsent(granted: Boolean)
}

object GameAnalyticsEvents {
    const val GAME_START = "game_start"
    const val GAME_END = "game_end"
    const val LEVEL_START = "level_start"
    const val LEVEL_COMPLETE = "level_complete"
    const val LEVEL_FAILED = "level_failed"
    const val CHALLENGE_START = "challenge_start"
    const val CHALLENGE_COMPLETE = "challenge_complete"
    const val CHALLENGE_FAILED = "challenge_failed"
    const val GAMEPLAY_DURATION = "gameplay_duration"
}
