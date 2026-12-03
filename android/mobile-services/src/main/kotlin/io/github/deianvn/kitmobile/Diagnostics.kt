package io.github.deianvn.kitmobile

import io.github.deianvn.kitmobile.core.KitMobileLogger
import io.github.deianvn.kitmobile.core.LogLevel

internal class Diagnostics(private val logger: KitMobileLogger?) {
    fun debug(message: String) = log(LogLevel.DEBUG, message)
    fun warning(message: String) = log(LogLevel.WARNING, message)

    inline fun attempt(failureMessage: String, action: () -> Unit): Boolean {
        return try {
            action()
            true
        } catch (_: Exception) {
            warning(failureMessage)
            false
        }
    }

    private fun log(level: LogLevel, message: String) {
        try {
            logger?.log(level, message)
        } catch (_: Exception) {
            // Diagnostics must not interfere with the host or provider.
        }
    }
}
