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
}
