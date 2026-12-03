package io.github.deianvn.kitmobile

internal class TestMainThread : MainThread {
    override var isCurrent = true
    private val queue = ArrayDeque<() -> Unit>()

    override fun dispatch(action: () -> Unit) {
        if (isCurrent) action() else queue.addLast(action)
    }

    fun runQueued() {
        check(isCurrent)
        while (queue.isNotEmpty()) queue.removeFirst()()
    }
}
