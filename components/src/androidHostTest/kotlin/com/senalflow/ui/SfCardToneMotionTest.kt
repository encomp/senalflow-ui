package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.senalflow.ui.tokens.SfColors
import com.senalflow.ui.tokens.SfMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A card's tone change is a tint: it fades over [SfMotion.STATE_CHANGE_LONG_MILLIS], and jumps under reduced motion. */
@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfCardToneMotionTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private var tone by mutableStateOf(SfCardTone.Default)
    private var seen = Color.Unspecified

    private fun show(reduced: Boolean) {
        compose.mainClock.autoAdvance = false
        compose.setContent { SfTheme(darkTheme = false, reducedMotion = reduced) { SfCard(tone = tone) { seen = LocalSfCardColor.current } } }
        compose.mainClock.advanceTimeByFrame()
        compose.runOnUiThread { tone = SfCardTone.Success }
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
    }

    @Test fun tone_change_takes_state_change_long() {
        show(reduced = false)
        compose.mainClock.advanceTimeBy(SfMotion.STATE_CHANGE_LONG_MILLIS * 3L / 5)
        assertNotEquals("still fading at 60 %", SfColors.light.primaryContainer, seen)
        compose.mainClock.advanceTimeBy(SfMotion.STATE_CHANGE_LONG_MILLIS * 2L / 5 + 32)
        assertEquals(SfColors.light.primaryContainer, seen)
    }

    @Test fun tone_change_jumps_under_reduced_motion() {
        show(reduced = true)
        compose.mainClock.advanceTimeByFrame()
        assertEquals(SfColors.light.primaryContainer, seen)
    }
}
