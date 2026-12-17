package com.senalflow.ui

import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A change of the "remove animations" setting while a window is open reaches SfTheme. Uses the compose rule, which
 * drives its own frames: a bare ComposeView never recomposes after a compose-rule test has run earlier in the same JVM.
 */
@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SystemReducedMotionChangeTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun setScale(scale: Float) {
        Settings.Global.putFloat(compose.activity.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, scale)
        compose.waitForIdle()
    }

    @Test fun a_change_while_open_is_picked_up() {
        var seen: Boolean? = null
        setScale(1f)
        compose.setContent { SfTheme { seen = LocalSfReducedMotion.current } }
        compose.waitForIdle()
        assertEquals(false, seen)
        setScale(0f)
        assertEquals(true, seen)
        setScale(1f)
        assertEquals(false, seen)
    }
}
