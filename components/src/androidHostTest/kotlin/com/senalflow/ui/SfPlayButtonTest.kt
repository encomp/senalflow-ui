package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfSizes
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfPlayButtonTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    // A playing show moves the ring every frame; only the ring's draw may read it, so the caller never recomposes.
    @Test fun progress_lambda_reads_in_draw_only() {
        val progress = mutableFloatStateOf(0f)
        var compositions = 0
        var primary = Color.Unspecified
        var track = Color.Unspecified
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(darkTheme = false) {
                SideEffect { compositions++ }
                primary = MaterialTheme.colorScheme.primary
                track = MaterialTheme.colorScheme.surfaceContainerHigh
                SfPlayButton(playing = true, onClick = {}, contentDescription = "Pause", Modifier.testTag("play"), progress = { progress.floatValue }, still = true)
            }
        }
        compose.mainClock.advanceTimeByFrame()
        // 3 o'clock is a quarter of the way round, 9 o'clock three quarters.
        fun ringAt(): Pair<Boolean, Boolean> {
            val image = compose.onNodeWithTag("play").captureToImage().toPixelMap()
            val r = compose.density.run { SfSizes.playRingTrack.toPx() } / 2 * image.width / compose.density.run { SfSizes.playRing.toPx() }
            val cx = image.width / 2
            val cy = image.height / 2
            fun filled(x: Int): Boolean { val c = image[x, cy]; return dist(c, primary) < dist(c, track) }
            return filled((cx + r).toInt()) to filled((cx - r).toInt())
        }
        assertEquals(false to false, ringAt())
        for ((value, expected) in listOf(0.5f to (true to false), 1f to (true to true))) {
            progress.floatValue = value
            Snapshot.sendApplyNotifications() // the clock is held, so nothing else tells the recomposer
            compose.mainClock.advanceTimeByFrame()
            assertEquals("ring at $value", expected, ringAt())
        }
        assertEquals("caller recomposed while the ring moved", 1, compositions)
    }

    // Source compatibility: an explicit null still picks the Float overload (an empty ring); this must keep compiling.
    @Test fun null_progress_compiles() {
        compose.setContent { SfTheme(darkTheme = false) { SfPlayButton(playing = false, onClick = {}, contentDescription = "Play", progress = null, still = true) } }
        compose.onNodeWithContentDescription("Play").assertExists()
    }

    // T1: the drop shadow caches a bitmap per distinct shadow, so its values must not follow the breathe (one bitmap a frame).
    @Test fun shadow_params_do_not_follow_breathe() {
        assertEquals(PlayShadow(18.dp, 6.dp, 0.28f), playShadow(PlayState.Paused))
        assertEquals(PlayShadow(28.dp, 10.dp, 0.42f), playShadow(PlayState.Breathing))
        assertEquals(PlayShadow(34.dp, 14.dp, 0.45f), playShadow(PlayState.Playing))
    }

    private fun dist(a: Color, b: Color) = abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue)
}
