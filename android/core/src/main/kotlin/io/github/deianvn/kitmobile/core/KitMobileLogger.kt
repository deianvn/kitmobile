package io.github.deianvn.kitmobile.core

enum class LogLevel { DEBUG, WARNING }

fun interface KitMobileLogger {
    fun log(level: LogLevel, message: String)
}
