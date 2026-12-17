package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import androidx.compose.ui.layout.boundsInRoot
import com.senalflow.ui.testing.captureStill
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** SfListItem tone, highlight, letter tile, image tile and min height. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfListItemToneTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun sfListItem_warning() = captureStill("screenshots/sfListItem_warning.png") { SfTheme(false) { OnBg { Warn() } } }
    @Test fun sfListItem_warning_dark() = captureStill("screenshots/sfListItem_warning_dark.png") { SfTheme(true) { OnBg { Warn() } } }
    @Test fun sfListItem_letter_tile_96dp() = captureStill("screenshots/sfListItem_letter_tile_96dp.png") {
        SfTheme(false) { OnBg { SfListItem("Netflix", supporting = "Works without Wi-Fi", leadingText = "N", minHeight = 96.dp, onClick = {}) } }
    }
    @Test fun sfListItem_image_tile() = captureStill("screenshots/sfListItem_image_tile.png") {
        SfTheme(false) { OnBg { SfListItem("Netflix", supporting = "Works without Wi-Fi", leadingImage = swatch(), leadingText = "X", leading = SfIcon.Tablet, minHeight = 96.dp, onClick = {}) } }
    }

    @Test fun listItem_warning_keeps_text() {
        compose.setContent { SfTheme(false) { Warn() } }
        compose.onNodeWithText("Needs the internet").assertIsDisplayed()
    }

    @Test fun listItem_minHeight_96() {
        compose.setContent { SfTheme(false) { Box { SfListItem("Netflix", Modifier.testTag("row"), minHeight = 96.dp) } } }
        val h = compose.onNodeWithTag("row").fetchSemanticsNode().size.height
        val min = with(compose.density) { 96.dp.roundToPx() }
        assertTrue("height $h below $min", h >= min)
    }

    @Test fun sfListItem_highlight_mid() {
        show(reduced = false)
        compose.mainClock.advanceTimeBy(210) // the bump's peak, tint about half in: unlike the reduced golden
        compose.onNodeWithTag("row").captureRoboImage("screenshots/sfListItem_highlight_mid.png")
    }

    @Test fun sfListItem_highlight_reduced() {
        show(reduced = true)
        compose.mainClock.advanceTimeBy(700)
        compose.onNodeWithTag("row").captureRoboImage("screenshots/sfListItem_highlight_reduced.png")
    }

    @Test fun highlight_mid_differs_from_reduced() {
        show(reduced = false)
        compose.mainClock.advanceTimeBy(210)
        val normal = compose.onNodeWithTag("row").captureToImage().toPixelMap()
        assertNotEquals(rest(), bg())
        val tintedNormal = bg()
        compose.mainClock.advanceTimeBy(3300)
        assertEquals(rest(), bg())
        assertNotEquals("tint at 210 ms is partial, reduced is full", tintedNormal, com.senalflow.ui.tokens.SfColors.light.primaryContainer)
        assertTrue(normal.width > 0)
    }

    // Letter tile is an SfAppIcon: a fixed square whose letter is sized in dp. If the letter were sized in sp it would
    // grow with the font (fontScale 2) and overflow the tile; its bounds must stay inside the tile's.
    @Test fun letter_is_not_clipped_at_font200() {
        compose.setContent {
            val d = androidx.compose.ui.platform.LocalDensity.current
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(d.density, fontScale = 2f)) {
                SfTheme(false) { SfListItem("Netflix", Modifier.testTag("row"), leadingText = "W", leadingImageSize = 24.dp) }
            }
        }
        val tile = compose.onNode(androidx.compose.ui.test.hasText("W"), useUnmergedTree = true).fetchSemanticsNode().layoutInfo.coordinates.parentLayoutCoordinates!!.boundsInRoot()
        val letter = compose.onNode(androidx.compose.ui.test.hasText("W"), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val side = with(compose.density) { 24.dp.toPx() }
        assertEquals(side, tile.width, 0.5f)
        // Robolectric's text metrics are fake, so also check the resolved size: half the tile in px, whatever the font scale.
        val results = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        compose.onNode(androidx.compose.ui.test.hasText("W"), useUnmergedTree = true).fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        val input = results.single().layoutInput
        assertEquals(side / 2, input.style.fontSize.value * input.density.fontScale * input.density.density, 0.5f)
        assertTrue("letter $letter outside tile $tile", letter.left >= tile.left - 0.5f && letter.right <= tile.right + 0.5f && letter.top >= tile.top - 0.5f && letter.bottom <= tile.bottom + 0.5f)
    }

    // The tile sets the row's height (100 dp tile + 16 dp padding), so equal heights mean equal tiles: no jump when the icon loads.
    @Test fun letter_and_image_leading_have_equal_size() {
        compose.setContent {
            SfTheme(false) {
                androidx.compose.foundation.layout.Column {
                    SfListItem("A", Modifier.testTag("letter"), leadingText = "A", leadingImageSize = 100.dp)
                    SfListItem("A", Modifier.testTag("image"), leadingImage = swatch(), leadingImageSize = 100.dp)
                }
            }
        }
        val letter = compose.onNodeWithTag("letter").fetchSemanticsNode().size.height
        val image = compose.onNodeWithTag("image").fetchSemanticsNode().size.height
        assertEquals(letter, image)
        assertTrue(letter >= with(compose.density) { 116.dp.roundToPx() })
    }

    @Test fun sfListItem_image_warning() = captureStill("screenshots/sfListItem_image_warning.png") {
        SfTheme(false) { OnBg { SfListItem("Netflix", supporting = "Needs the internet", leadingImage = swatch(), leadingTone = SfCardTone.Warning, onClick = {}) } }
    }
    @Test fun sfListItem_image_warning_dark() = captureStill("screenshots/sfListItem_image_warning_dark.png") {
        SfTheme(true) { OnBg { SfListItem("Netflix", supporting = "Needs the internet", leadingText = "N", leadingTone = SfCardTone.Warning, onClick = {}) } }
    }

    @Test fun sfListItem_highlight_mid_dark() {
        show(reduced = false, dark = true)
        compose.mainClock.advanceTimeBy(210)
        compose.onNodeWithTag("row").captureRoboImage("screenshots/sfListItem_highlight_mid_dark.png")
    }

    // At the 500 ms mark the headline must still be onSurface, not a colour that snaps with the container's content colour.
    @Test fun headline_color_is_steady_through_highlight() {
        show(reduced = false, dark = true)
        fun ink(): Int {
            val img = compose.onNodeWithTag("row").captureToImage().toPixelMap()
            var best = 0f; var out = 0
            for (x in 0 until img.width / 2) for (y in 0 until img.height / 2) { val c = img[x, y]; val l = c.red + c.green + c.blue; if (l > best) { best = l; out = c.hashCode() } }
            return out
        }
        compose.mainClock.advanceTimeBy(300)
        val before = ink()
        compose.mainClock.advanceTimeBy(600)
        assertEquals("headline ink changed mid-tint", before, ink())
    }

    @Test fun listItem_highlight_tints_then_settles() {
        show(reduced = false)
        compose.mainClock.advanceTimeBy(700)
        assertNotEquals(rest(), bg())
        compose.mainClock.advanceTimeBy(2800)
        assertEquals(rest(), bg())
    }

    @Test fun listItem_highlight_settles() {
        show(reduced = true)
        compose.mainClock.advanceTimeBy(700)
        assertNotEquals(rest(), bg())
        compose.mainClock.advanceTimeBy(2800)
        assertEquals(rest(), bg())
    }

    @Test fun listItem_highlight_bumps_once_then_returns() {
        show(reduced = false)
        compose.mainClock.advanceTimeBy(210)
        val peak = area()
        compose.mainClock.advanceTimeBy(3300)
        val late = area()
        assertTrue("peak $peak should be well above settled $late", peak - late > 2000)
    }

    @Test fun listItem_highlight_no_bump_when_reduced() {
        show(reduced = true)
        compose.mainClock.advanceTimeBy(210)
        val early = area()
        compose.mainClock.advanceTimeBy(3300)
        val late = area()
        assertTrue("area moved from $early to $late", kotlin.math.abs(early - late) < 500) // edge pixels shift with the tint
    }

    /** Pixels that are not the page background; the bump scales the draw, not the layout box. */
    private fun area(): Int {
        val img = compose.onRoot().captureToImage().toPixelMap()
        val page = img[0, 0]
        var n = 0
        for (x in 0 until img.width) for (y in 0 until img.height) if (img[x, y] != page) n++
        return n
    }

    private fun show(reduced: Boolean, dark: Boolean = false) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(dark, reducedMotion = reduced) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.padding(SfSpacing.xl)) { SfListItem("Netflix", Modifier.testTag("row"), supporting = "Works without Wi-Fi", highlight = true) }
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    private fun bg(): Color {
        val img: ImageBitmap = compose.onNodeWithTag("row").captureToImage()
        return img.toPixelMap()[img.width - 12, img.height / 2]
    }

    private fun rest(): Color = com.senalflow.ui.tokens.SfColors.light.surfaceContainer
}

@Composable
private fun OnBg(content: @Composable () -> Unit) =
    Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.padding(SfSpacing.m)) { content() } }

@Composable
private fun Warn() = SfListItem("Netflix", supporting = "Needs the internet", leading = SfIcon.Alert, leadingTone = SfCardTone.Warning, trailing = { SfIconImage(SfIcon.ChevronRight, null) }, onClick = {})

private fun swatch(): ImageBitmap {
    val b = ImageBitmap(56, 56)
    androidx.compose.ui.graphics.Canvas(b).drawRect(androidx.compose.ui.geometry.Rect(0f, 0f, 56f, 56f), androidx.compose.ui.graphics.Paint().apply { color = Color(0xFFE0457B) })
    return b
}
