package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Motion at fixed clock times: the clock only moves when the test advances it. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class MotionTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show(reduced: Boolean = false, content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(darkTheme = false, reducedMotion = reduced) {
                Surface(Modifier.testTag(TAG), color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.padding(SfSpacing.xl)) { content() }
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    /** A state change from outside, applied before the next frame. */
    private fun change(block: () -> Unit) {
        compose.runOnUiThread(block)
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
    }

    private fun at(millis: Long, name: String? = null): ImageBitmap {
        compose.mainClock.advanceTimeBy(millis)
        if (name != null) compose.onNodeWithTag(TAG).captureRoboImage("screenshots/motion_$name.png")
        return compose.onNodeWithTag(TAG).captureToImage()
    }

    @Test fun link_dots_travel_to_linked_tablets() {
        show { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(true, false)) } }
        val early = at(300, "link_dots_300ms")
        val later = at(600, "link_dots_900ms")
        assertFalse("dots moved", early.same(later))
    }

    @Test fun link_dots_stay_off_unlinked_tablets() {
        show { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(false)) } }
        assertTrue(at(300).same(at(600)))
    }

    @Test fun play_button_breathes_while_paused() {
        show { SfPlayButton(playing = false, onClick = {}, contentDescription = "Play") }
        val rest = at(0)
        val peak = at(1400, "play_breathe_1400ms")
        assertFalse("button grew", rest.same(peak))
    }

    @Test fun play_button_halo_while_playing() {
        show { SfPlayButton(playing = true, onClick = {}, contentDescription = "Pause") }
        val a = at(600, "play_halo_600ms")
        assertFalse("halo moved", a.same(at(600)))
    }

    @Test fun status_dot_pings_when_online() {
        show { SfStatusDot(true, contentDescription = "Online") }
        assertFalse(at(100).same(at(500, "status_ping_600ms")))
    }

    @Test fun play_icon_swaps_with_a_turn() {
        var playing by mutableStateOf(false)
        show(reduced = true) { SfPlayButton(playing = playing, onClick = {}, contentDescription = "Play") }
        change { playing = true }
        val next = at(32)
        assertTrue("reduced motion jumps to the pause icon", next.same(at(1000)))
    }

    @Test fun play_icon_turns_while_swapping() {
        var playing by mutableStateOf(true)
        show { SfPlayButton(playing = playing, onClick = {}, contentDescription = "Pause", enabled = false) }
        change { playing = false }
        val mid = at(100, "play_swap_100ms")
        assertFalse("still turning", mid.same(at(1000)))
    }

    @Test fun new_link_draws_in_then_dots_start() {
        var linkingIn by mutableStateOf(emptySet<Int>())
        show { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(true), linkingIn = linkingIn) } }
        change { linkingIn = setOf(0) }
        at(200, "link_in_200ms")
        at(300, "link_in_500ms")
        at(1000, "link_in_1500ms")
    }

    @Test fun success_burst_plays_once() {
        show { Box(Modifier.padding(80.dp, 110.dp)) { SfSuccessBurst() } }
        val a = at(150, "success_150ms")
        val b = at(350, "success_500ms")
        val end = at(1000, "success_end")
        assertFalse(a.same(b))
        assertTrue("still once done", end.same(at(1000)))
    }

    @Test fun wrong_entry_shakes_the_error() {
        var error by mutableStateOf<String?>(null)
        show { SfTextField("K7QPM", {}, "Code from your phone", error = error) }
        change { error = "That code doesn't match." }
        val shaking = at(80, "shake_80ms")
        assertFalse("still once done", shaking.same(at(1000)))
    }

    @Test fun scan_line_glides_over_the_frame() {
        show { SfScanFrame { Box(Modifier.width(120.dp).padding(60.dp)) } }
        assertFalse(at(200, "scan_200ms").same(at(1000, "scan_1200ms")))
    }

    @Test fun reduced_motion_stops_every_loop() {
        show(reduced = true) {
            androidx.compose.foundation.layout.Column {
                Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(true, true)) }
                SfPlayButton(playing = false, onClick = {}, contentDescription = "Play")
                SfPlayButton(playing = true, onClick = {}, contentDescription = "Pause")
                SfStatusDot(true, contentDescription = "Online")
                SfScanFrame { Box(Modifier.width(120.dp).padding(60.dp)) }
                SfLinkLine()
            }
        }
        val start = at(0, "reduced_0ms")
        assertTrue("nothing moves", start.same(at(900)))
        assertTrue("nothing moves", start.same(at(1300, "reduced_2200ms")))
    }
}

private const val TAG = "motion"

private fun ImageBitmap.same(other: ImageBitmap): Boolean {
    if (width != other.width || height != other.height) return false
    val a = toPixelMap()
    val b = other.toPixelMap()
    for (x in 0 until width) for (y in 0 until height) if (a[x, y] != b[x, y]) return false
    return true
}
