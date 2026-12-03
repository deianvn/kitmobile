package io.github.deianvn.kitmobile.core

enum class AppAudience { GENERAL, CHILD_DIRECTED }

enum class FullScreenContent { INTERSTITIAL, REWARDED, PRIVACY }

interface FullScreenContentListener {
    fun onFullScreenContentStarted(content: FullScreenContent) {}
    fun onFullScreenContentFinished(content: FullScreenContent) {}
}

fun interface Subscription {
    fun cancel()
}
