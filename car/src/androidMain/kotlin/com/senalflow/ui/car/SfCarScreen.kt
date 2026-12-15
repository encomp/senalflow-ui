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
import kotlinx.coroutines.launch

/** Base screen: re-renders on dark-mode change and throttles refreshes. */
public abstract class SfCarScreen(
    context: CarContext,
    private val minRefreshMillis: Long = REFRESH_MIN_MILLIS,
) : Screen(context) {
    private val handler = Handler(Looper.getMainLooper())
    private var lastRun = Long.MIN_VALUE / 2
    private var trailing: Runnable? = null
    private var dark = context.isDarkMode

    init {
        // shortcut: the library gives screens no config callback, so dark mode is checked on each start, not live.
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                if (carContext.isDarkMode != dark) { dark = carContext.isDarkMode; refresh() }
            }

            override fun onDestroy(owner: LifecycleOwner) {
                trailing?.let(handler::removeCallbacks)
                trailing = null
            }
        })
    }

    /** Collects [flow] while the screen is STARTED and calls [refresh] for each value. */
    protected fun <T> invalidateOn(flow: Flow<T>, onValue: (T) -> Unit = {}) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                flow.collect { onValue(it); refresh() }
            }
        }
    }

    /** invalidate() now, or once at the end of the current window if one ran less than [minRefreshMillis] ago. */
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
