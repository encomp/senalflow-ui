package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import com.senalflow.ui.tokens.SfSizes
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** TalkBack reads a tile as one button: title, service, then each tablet's badge. */
@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfTitleTileSemanticsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun title_tile_is_one_button() {
        compose.setContent {
            SfTheme(darkTheme = false) {
                SfTitleTile("Moon Bakery", "Netflix", 0, {}) {
                    SfTabletBadge("E", SfBadgeKind.CanPlay, "Ethan: can play")
                    SfTabletBadge("N", SfBadgeKind.Missing, "Nate: Netflix isn't on this tablet")
                }
            }
        }
        val isButton = SemanticsMatcher("is a button") { it.config.getOrNull(SemanticsProperties.Role) == Role.Button }
        assertEquals(1, compose.onAllNodes(isButton).fetchSemanticsNodes().size)
        val node = compose.onNode(isButton).fetchSemanticsNode()
        val text = node.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { it.text }
        assertTrue(text, "Moon Bakery" in text && "Netflix" in text)
        val descriptions = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
        assertTrue(descriptions.toString(), descriptions.any { it == "Ethan: can play" } && descriptions.any { it.startsWith("Nate:") })
    }

    // Not merged (a Show detail row): TalkBack reads "Ethan: can play" once, never the letter on its own.
    @Test fun tablet_badge_is_one_node_without_its_letter() {
        compose.setContent { SfTheme(darkTheme = false) { SfTabletBadge("E", SfBadgeKind.CanPlay, "Ethan: can play") } }
        // A content description of its own, and no child node: the letter "E" is never read by itself. The default tree is the
        // one accessibility walks; the unmerged one still lists cleared children.
        val badge = compose.onNodeWithContentDescription("Ethan: can play").fetchSemanticsNode()
        assertEquals(emptyList<Any>(), badge.children.map { it.config })
    }

    @Test fun badges_stay_round_and_inside_tile_at_font200_narrowest() = badgesFit(SfSizes.titleTileMin)

    @Test fun badges_stay_round_and_inside_tile_at_font200_wide() = badgesFit(200.dp)

    private fun badgesFit(width: androidx.compose.ui.unit.Dp) {
        run {
            compose.setContent {
                val d = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f)) {
                    SfTheme(darkTheme = false) {
                        SfTitleTile("Moon Bakery", "Netflix", 0, {}, Modifier.width(width).testTag("tile")) {
                            SfTabletBadge("E", SfBadgeKind.CanPlay, "Ethan: can play")
                            SfTabletBadge("N", SfBadgeKind.Missing, "Nate: Netflix isn't on this tablet")
                            SfTabletBadge("M", SfBadgeKind.Unknown, "Mia: not checked yet")
                        }
                    }
                }
            }
            val letters = mapOf("Ethan" to "E", "Nate" to "N", "Mia" to "M")
            val tile = compose.onNodeWithTag("tile").fetchSemanticsNode().boundsInRoot
            for (d in listOf("Ethan", "Nate", "Mia")) {
                val b = compose.onNode(SemanticsMatcher("badge $d") { n ->
                    n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { it.startsWith(d) }
                }, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
                assertEquals("$d round at $width", b.width, b.height, 0.5f)
                assertEquals("$d size at $width", compose.density.run { 24.dp.toPx() } , b.width, 0.5f)
                val letterNode = compose.onNode(hasText(letters.getValue(d)) and hasAnyAncestor(SemanticsMatcher("badge $d") { n ->
                    n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { it.startsWith(d) }
                }), useUnmergedTree = true).fetchSemanticsNode()
                val results = mutableListOf<TextLayoutResult>()
                letterNode.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
                // Robolectric's text metrics are fake, so check the resolved style: the glyph line must fit the circle.
                val input = results.single().layoutInput
                val scale = input.density.fontScale * input.density.density
                val line = input.style.lineHeight.value * scale
                assertTrue("$d letter line $line px taller than circle ${b.height} at $width", line <= b.height + 0.5f)
                assertTrue("$d inside tile at $width: $b vs $tile", b.left >= tile.left && b.right <= tile.right && b.bottom <= tile.bottom && b.top >= tile.top)
            }
        }
    }
}
