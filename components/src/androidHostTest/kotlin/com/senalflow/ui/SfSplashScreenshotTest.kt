package com.senalflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import com.senalflow.ui.testing.captureStill
import com.senalflow.ui.tokens.SfColors
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** SfSplash at key moments on a phone. The splash takes its colors from its style, so there is no dark variant. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class SfSplashScreenshotTest {
    private val tile = Rect(48f, 140f, 176f, 268f)

    @Test fun full_600() = shot("sf_splash_full_600", SfSplashLength.Full, 600)
    @Test fun full_1400() = shot("sf_splash_full_1400", SfSplashLength.Full, 1400)
    @Test fun full_2000() = shot("sf_splash_full_2000", SfSplashLength.Full, 2000)
    @Test fun fly_2300_tile() = shot("sf_splash_fly_2300_tile", SfSplashLength.Full, 2300, tile)
    @Test fun fly_no_tile() = shot("sf_splash_fly_no_tile", SfSplashLength.Full, 2300)
    @Test fun iris_2350() = shot("sf_splash_iris_2350", SfSplashLength.Full, 2350, iris = true)
    @Test fun short_100() = shot("sf_splash_short_100", SfSplashLength.Short, 100)
    @Test fun short_400() = shot("sf_splash_short_400", SfSplashLength.Short, 400)
    @Test fun short_800() = shot("sf_splash_short_800", SfSplashLength.Short, 800, tile)
    @Test fun reduced() = shot("sf_splash_reduced", SfSplashLength.Full, 0, reduced = true)

    private fun shot(name: String, length: SfSplashLength, millis: Int, tile: Rect? = null, iris: Boolean = false, reduced: Boolean = false) {
        val style = if (iris) sampleStyle(SfSplashHandoff.Iris) else sampleStyle()
        val target = tile?.let { SfSplashTarget().apply { this.tile = it } }
        captureStill("screenshots/$name.png") {
            // The screen under the splash, so a hand-off shows what it reveals.
            Box(Modifier.fillMaxSize().background(SfColors.light.background)) {
                SfSplashScene(style, target, length) { sfSplashFrame(millis, length, reduced, style.name.length) }
            }
        }
    }
}
