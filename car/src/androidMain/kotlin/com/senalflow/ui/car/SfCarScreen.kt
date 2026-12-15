package com.senalflow.ui.car

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/** Base screen: throttles refreshes and collects flows while STARTED. */
public abstract class SfCarScreen(
    context: CarContext,
    private val minRefreshMillis: Long = REFRESH_MIN_MILLIS,
) : Screen(context) {
    private val handler = Handler(Looper.getMainLooper())
    private var lastRun = Long.MIN_VALUE / 2
    private var trailing: Runnable? = null

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                trailing?.let(handler::removeCallbacks)
                trailing = null
            }
        })
    }

    /** Main thread. Collects [flow] while the screen is STARTED and calls [refresh] for each value that differs from the last. */
    protected fun <T> invalidateOn(flow: Flow<T>, onValue: (T) -> Unit = {}) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                flow.distinctUntilChanged().collect { onValue(it); refresh() }
            }
        }
    }

    /** Main thread. invalidate() now, or once at the end of the current window if one ran less than [minRefreshMillis] ago. */
    protected fun refresh() {
        if (trailing != null) return // the pending run renders the latest state
        val wait = lastRun + minRefreshMillis - SystemClock.uptimeMillis()
        if (wait <= 0) run() else Runnable { trailing = null; run() }.also { trailing = it; handler.postDelayed(it, wait) }
    }

    private fun run() {
        lastRun = SystemClock.uptimeMillis()
        invalidate()
    }

    public companion object {
        public const val REFRESH_MIN_MILLIS: Long = 1_000
    }
}
