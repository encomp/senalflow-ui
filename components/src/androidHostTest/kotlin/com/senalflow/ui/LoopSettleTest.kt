package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** #105: steady loops (playing, linked) rest after [SfMotion.SETTLE_MILLIS]; waiting loops never do. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "xxhdpi")
class LoopSettleTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var active by mutableStateOf(true)

    /** One gated breathe loop inside an SfScreen; returns a reader of the value last seen in draw (rest is -1). */
    private fun loop(settle: Boolean): () -> Float {
        var seen = -2f
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(darkTheme = false, reducedMotion = false) { // Robolectric reads as "remove animations"
                SfScreen(Modifier.testTag(TAG)) {
                    val gate = rememberSfLoopGate()
                    val v = gate.loop(SfMotion.breathe, rest = -1f, active = active, settle = settle)
                    Box(gate.modifier.size(40.dp).drawBehind { seen = v.value })
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        return { seen }
    }

    /** Moves the clock, then draws (a capture), so drawBehind reads the value at that time. */
    private fun at(millis: Long) {
        compose.mainClock.advanceTimeBy(millis)
        compose.onNodeWithTag(TAG).captureToImage()
    }
    private fun running(v: Float) = v in 0f..1f

    @Test fun steady_loop_rests_then_plays_again_on_a_touch() {
        val seen = loop(settle = true)
        at(700)
        assertTrue("running at first: ${seen()}", running(seen()))
        at(SfMotion.SETTLE_MILLIS.toLong())
        assertEquals("settled at rest", -1f, seen())
        compose.onNodeWithTag(TAG).performTouchInput { down(center); up() }
        Snapshot.sendApplyNotifications() // the touch's write, as a frame would apply it
        at(700)
        assertTrue("a touch plays it again", running(seen()))
        at(SfMotion.SETTLE_MILLIS.toLong())
        assertEquals("and it settles again", -1f, seen())
    }

    @Test fun steady_loop_plays_again_on_a_state_change() {
        val seen = loop(settle = true)
        at(SfMotion.SETTLE_MILLIS + 700L)
        assertEquals(-1f, seen())
        compose.runOnUiThread { active = false }
        Snapshot.sendApplyNotifications()
        at(100)
        compose.runOnUiThread { active = true }
        Snapshot.sendApplyNotifications()
        at(700)
        assertTrue(running(seen()))
    }

    @Test fun waiting_loop_never_settles() {
        val seen = loop(settle = false)
        at(SfMotion.SETTLE_MILLIS * 3L + 700)
        assertTrue("never frozen: ${seen()}", running(seen()))
    }

    private companion object { const val TAG = "screen" }
}
