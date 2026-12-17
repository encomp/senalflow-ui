package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import com.senalflow.ui.testing.captureStill
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** SfAppIcon: the launcher image or the letter tile, at the sizes Showtrip uses; and the icon slots on the tile and card. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfAppIconTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun image_sizes() = shot("sfAppIcon_image_sizes", false) { Sizes(solidBitmap()) }
    @Test fun letter_sizes() = shot("sfAppIcon_letter_sizes", false) { Sizes(null) }
    @Test fun dark() = shot("sfAppIcon_dark", true) { Column2 { Sizes(solidBitmap()); Sizes(null) } }
    @Test fun title_tile_with_app_icon() = shot("sfTitleTile_with_app_icon", false) {
        SfTitleTile("Moon Bakery", "Netflix", 0, {}, Modifier.width(170.dp), appIcon = { SfAppIcon(solidBitmap(), "Netflix", 24.dp) }) {
            SfTabletBadge("E", SfBadgeKind.CanPlay, "Ethan: can play")
        }
    }
    @Test fun playback_card_with_app_icon() = shot("sfPlaybackCard_with_app_icon", false) {
        PlaybackSample(appIcon = { SfAppIcon(null, "Netflix", 20.dp) })
    }

    @Test fun app_icon_is_not_announced() {
        compose.setContent { SfTheme(false) { Sizes(solidBitmap()); Sizes(null) } }
        val described = SemanticsMatcher("has a content description") { it.config.getOrNull(SemanticsProperties.ContentDescription) != null }
        assertEquals(0, compose.onAllNodes(described, useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    @Test fun title_tile_reads_same_with_icon() {
        var withIcon by mutableStateOf(false)
        compose.setContent {
            SfTheme(false) { SfTitleTile("Moon Bakery", "Netflix", 0, {}, appIcon = if (withIcon) ({ SfAppIcon(null, "Netflix", 24.dp) }) else null) {} }
        }
        val isButton = SemanticsMatcher("button") { it.config.getOrNull(SemanticsProperties.Role) != null }
        fun read(): String {
            val n = compose.onNode(isButton).fetchSemanticsNode().config
            return n.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { it.text } + n.getOrNull(SemanticsProperties.ContentDescription)
        }
        val without = read()
        assertTrue(without.contains("Moon Bakery"))
        withIcon = true
        compose.waitForIdle()
        assertEquals(without, read())
    }

    @Test fun letter_fits_its_square_at_font200() {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f)) {
                SfTheme(false) { Box(Modifier.testTag("icon")) { SfAppIcon(null, "netflix", 24.dp) } }
            }
        }
        val b = compose.onNodeWithTag("icon").fetchSemanticsNode().boundsInRoot
        assertEquals(compose.density.run { 24.dp.toPx() }, b.width, 0.5f)
        assertEquals(b.width, b.height, 0.5f)
        val node = compose.onNode(hasText("N"), useUnmergedTree = true).fetchSemanticsNode()
        val results = mutableListOf<TextLayoutResult>()
        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        val input = results.single().layoutInput
        // Robolectric's text metrics are fake: check the resolved style. 12 dp font, not 24 dp from fontScale 2.
        assertEquals(12f * input.density.density, input.style.fontSize.value * input.density.density * input.density.fontScale, 0.5f)
    }

    @Test fun blank_and_symbol_names_do_not_crash() {
        compose.setContent { SfTheme(false) { Row { SfAppIcon(null, "", 24.dp); SfAppIcon(null, "  ", 24.dp); SfAppIcon(null, "+Plus", 24.dp) } } }
        compose.onNode(hasText("+"), useUnmergedTree = true).assertExists()
    }

    @Test fun emoji_name_keeps_whole_emoji() {
        compose.setContent { SfTheme(false) { SfAppIcon(null, "\uD83C\uDFAC Movies", 24.dp) } }
        compose.onNode(hasText("\uD83C\uDFAC"), useUnmergedTree = true).assertExists()
    }

    @Test fun title_tile_chip_does_not_cover_two_line_title_at_font200() {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f)) {
                SfTheme(false) {
                    SfTitleTile("Moon Bakery Adventures", "Netflix", 0, {}, Modifier.width(170.dp),
                        appIcon = { Box(Modifier.testTag("chipIcon")) { SfAppIcon(null, "Netflix", 24.dp) } }) {}
                }
            }
        }
        val icon = compose.onNodeWithTag("chipIcon", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val title = compose.onNode(hasText("Moon Bakery", substring = true), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue("icon $icon overlaps title $title", icon.bottom <= title.top + 0.5f || icon.intersect(title).let { it.width <= 0f || it.height <= 0f })
    }

    @Test fun playback_card_reads_same_with_icon() {
        var withIcon by mutableStateOf(false)
        compose.setContent {
            SfTheme(false) { PlaybackSample(appIcon = if (withIcon) ({ SfAppIcon(null, "Netflix", 20.dp) }) else null) }
        }
        fun read(): String = compose.onAllNodes(SemanticsMatcher("any") { true }).fetchSemanticsNodes().joinToString("|") {
            it.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { t -> t.text } + it.config.getOrNull(SemanticsProperties.ContentDescription)
        }
        val without = read()
        withIcon = true
        compose.waitForIdle()
        assertEquals(without, read())
    }

    private fun shot(name: String, dark: Boolean, content: @Composable () -> Unit) = captureStill("screenshots/$name.png") {
        SfTheme(dark) { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.padding(SfSpacing.m)) { content() } } }
    }
}

private val SIZES: List<Dp> = listOf(20.dp, 24.dp, 40.dp, 56.dp, 64.dp)

@Composable
private fun Sizes(image: ImageBitmap?) =
    Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s), verticalAlignment = Alignment.CenterVertically) {
        for (s in SIZES) SfAppIcon(image, "Netflix", s)
    }

@Composable
private fun Column2(content: @Composable () -> Unit) =
    androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) { content() }

/** A solid-colour stand-in for a launcher icon, made in code. */
private fun solidBitmap(): ImageBitmap = ImageBitmap(64, 64).also {
    Canvas(it).drawRect(0f, 0f, 64f, 64f, Paint().apply { color = Color(0xFFE50914) })
}
