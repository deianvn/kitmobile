package io.github.deianvn.kitmobile

import io.github.deianvn.kitmobile.core.FullScreenContent
import io.github.deianvn.kitmobile.core.FullScreenContentListener
import io.github.deianvn.kitmobile.core.Subscription
import java.util.concurrent.CopyOnWriteArrayList

/** Presentations are main-thread confined. Listener registration is thread-safe. */
internal class FullScreenCoordinator(private val onListenerError: () -> Unit = {}) {
    private class Registration(val listener: FullScreenContentListener)

    private val listeners = CopyOnWriteArrayList<Registration>()
    private var active: Presentation? = null

    val isBusy: Boolean get() = active != null

    fun addListener(listener: FullScreenContentListener): Subscription {
        val registration = Registration(listener)
        listeners.add(registration)
        return Subscription { listeners.remove(registration) }
    }

    fun reserve(content: FullScreenContent): Presentation? {
        if (isBusy) return null
        return Presentation(content).also { active = it }
    }

    inner class Presentation(private val content: FullScreenContent) {
        var wasPresented = false
            private set
        private var done = false
        private var notifyingStart = false
        private var pendingCompletion: (() -> Unit)? = null
        private var notified = emptyList<Registration>()

        fun presented() {
            if (done || wasPresented) return
            wasPresented = true
            notified = listeners.toTypedArray().asList()
            notifyingStart = true
            try {
                notifyListeners(notified) { it.onFullScreenContentStarted(content) }
            } finally {
                notifyingStart = false
                val completion = pendingCompletion
                pendingCompletion = null
                if (completion != null) finish(completion)
            }
        }

        fun complete(onComplete: () -> Unit) {
            if (done) return
            done = true
            if (notifyingStart) {
                pendingCompletion = onComplete
            } else {
                finish(onComplete)
            }
        }

        private fun finish(onComplete: () -> Unit) {
            try {
                notifyListeners(notified) { it.onFullScreenContentFinished(content) }
            } finally {
                notified = emptyList()
                active = null
            }
            onComplete()
        }
    }

    private inline fun notifyListeners(
        registrations: List<Registration>,
        notify: (FullScreenContentListener) -> Unit,
    ) {
        for (registration in registrations) {
            if (registration !in listeners) continue
            try {
                notify(registration.listener)
            } catch (_: Exception) {
                onListenerError()
            }
        }
    }
}
