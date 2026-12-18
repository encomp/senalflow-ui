package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.github.takahirom.roborazzi.captureRoboImage
import com.senalflow.ui.tokens.SfColors
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** sfHighlight: SfListItem's tint and one bump, for a row that is not an SfListItem. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfHighlightTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun sfHighlight_mid() {
        show(reduced = false)
        compose.mainClock.advanceTimeBy(210) // the bump's peak, tint about half in
        compose.onNodeWithTag("row").captureRoboImage("screenshots/sfHighlight_mid.png")
    }

    @Test fun sfHighlight_mid_dark() {
        show(reduced = false, dark = true)
        compose.mainClock.advanceTimeBy(210)
        compose.onNodeWithTag("row").captureRoboImage("screenshots/sfHighlight_mid_dark.png")
    }

    @Test fun tint_comes_in_then_fades_back_to_the_background() {
        show(reduced = false)
        compose.mainClock.advanceTimeBy(210)
        assertNotEquals(rest(), bg())
        compose.mainClock.advanceTimeBy(3_300)
        assertEquals(rest(), bg())
    }

    @Test fun adds_no_semantics_of_its_own() {
        compose.setContent {
            SfTheme(false, reducedMotion = true) {
                Box(Modifier.testTag("plain")) { SfText("Bluey") }
                Box(Modifier.testTag("lit").sfHighlight(true)) { SfText("Bluey") }
            }
        }
        fun keys(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config.map { it.key.name }.filter { it != "TestTag" }
        assertEquals(keys("plain"), keys("lit"))
    }

    private fun show(reduced: Boolean, dark: Boolean = false) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(dark, reducedMotion = reduced) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.padding(SfSpacing.xl)) {
                        Box(Modifier.testTag("row").sfHighlight(true).padding(SfSpacing.m)) { SfText("Bluey") }
                    }
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    private fun bg(): Color {
        val img = compose.onNodeWithTag("row").captureToImage()
        return img.toPixelMap()[img.width - 4, img.height / 2]
    }

    private fun rest(): Color = SfColors.light.background
}
