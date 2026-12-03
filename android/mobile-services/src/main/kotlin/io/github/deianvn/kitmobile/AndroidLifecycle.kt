package io.github.deianvn.kitmobile

import android.app.Activity
import android.app.Application.ActivityLifecycleCallbacks
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import java.lang.ref.WeakReference

internal interface MainThread {
    val isCurrent: Boolean
    fun dispatch(action: () -> Unit)
}

internal class AndroidMainThread : MainThread {
    private val looper = Looper.getMainLooper()
    private val handler = Handler(looper)

    override val isCurrent: Boolean get() = Looper.myLooper() == looper

    override fun dispatch(action: () -> Unit) {
        if (isCurrent) action() else handler.post { action() }
    }
}

/** Main-thread confined. Multiple activities may be resumed in multi-window mode. */
internal class ResumedHosts<T : Any>(private val isValid: (T) -> Boolean) {
    private val hosts = mutableListOf<WeakReference<T>>()

    val current: T?
        get() {
            hosts.removeAll { it.get()?.let(isValid) != true }
            return hosts.lastOrNull()?.get()
        }

    fun resume(host: T) {
        remove(host)
        hosts.add(WeakReference(host))
    }

    fun remove(host: T) {
        hosts.removeAll { it.get().let { existing -> existing == null || existing === host } }
    }
}

internal class ForegroundActivityTracker(
    private val onResumed: (Activity) -> Unit,
) : ActivityLifecycleCallbacks {
    private val hosts = ResumedHosts<Activity> { !it.isFinishing && !it.isDestroyed }
    val current: Activity? get() = hosts.current

    override fun onActivityResumed(activity: Activity) {
        hosts.resume(activity)
        if (current === activity) onResumed(activity)
    }

    override fun onActivityPaused(activity: Activity) = hosts.remove(activity)
    override fun onActivityStopped(activity: Activity) = hosts.remove(activity)
    override fun onActivityDestroyed(activity: Activity) = hosts.remove(activity)
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
}
