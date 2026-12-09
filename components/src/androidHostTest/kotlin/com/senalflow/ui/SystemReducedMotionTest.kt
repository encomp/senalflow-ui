package com.senalflow.ui

import android.os.Looper
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config

/** SfTheme's default reads the system's "remove animations" setting (animator duration scale 0) in real windows. */
@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SystemReducedMotionTest {
    private var seen: Boolean? = null

    private fun open(): ActivityController<ComponentActivity> {
        val window = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        window.get().setContentView(ComposeView(window.get()).apply { setContent { SfTheme { seen = LocalSfReducedMotion.current } } })
        shadowOf(Looper.getMainLooper()).idle()
        return window
    }

    private fun setScale(scale: Float) {
        val app = RuntimeEnvironment.getApplication()
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, scale)
        shadowOf(Looper.getMainLooper()).idle()
    }

    /** Every window closed, the process alive, the setting changed: the next window must not start from a stale value. */
    @Test fun a_window_opened_after_the_setting_changed_reads_it() {
        setScale(1f)
        val first = open()
        assertEquals(false, seen)
        first.pause().stop().destroy()
        shadowOf(Looper.getMainLooper()).idle()
        setScale(0f)
        open()
        assertEquals(true, seen)
    }

    @Test fun animations_on_is_full_motion() {
        setScale(1f)
        open()
        assertEquals(false, seen)
    }

    @Test fun a_change_while_open_is_picked_up() {
        setScale(1f)
        open()
        setScale(0f)
        assertEquals(true, seen)
        setScale(1f)
        assertEquals(false, seen)
    }
}
