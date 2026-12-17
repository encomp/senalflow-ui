package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** SfMediaTile and SfTitleTile at 200 % font: every line of text is laid out in full, wrapping instead of cutting. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfTileLargeFontTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun media_badge_fully_laid_out_at_font200() = assertNoOverflow("100 min") { SfMediaTile(badge = "100 min") }

    @Test fun title_fully_laid_out_at_font200() = assertNoOverflow("Minions: The Rise of Gru") { Tile() }

    @Test fun supporting_fully_laid_out_at_font200() = assertNoOverflow("Disney Plus and Netflix together") { Tile() }

    // The tile text is hidden from accessibility (or merged), so read the layout from the unmerged tree.
    private fun assertNoOverflow(text: String, content: @Composable () -> Unit) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f)) { SfTheme(false) { content() } }
        }
        val node = compose.onNode(hasText(text), useUnmergedTree = true).fetchSemanticsNode()
        val results = mutableListOf<TextLayoutResult>()
        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        val r = results.single()
        // Cut text is either a line limit or a clipped height. hasVisualOverflow is no use here: it also flags a line narrower than its box.
        assertEquals("'$text' has a line limit", Int.MAX_VALUE, r.layoutInput.maxLines)
        assertFalse("'$text' cut off at the bottom", r.multiParagraph.didExceedMaxLines || r.size.height < r.multiParagraph.height)
    }
}

@Composable
private fun Tile() = SfTitleTile("Minions: The Rise of Gru", "Disney Plus and Netflix together", 0, {}, Modifier.width(170.dp)) {}
