package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfSizes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The tick is its own checkbox, the text one focus stop, and nothing is cut at 200 % font. */
@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "w600dp-h800dp")
class SfAppCheckRowSemanticsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun row(problem: String? = null, fontScale: Float = 1f) = compose.setContent {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale)) {
            SfTheme(false) {
                var done by remember { mutableStateOf(false) }
                SfAppCheckRow(
                    "Netflix", STEPS, done, { done = it }, { SfButton("Open Netflix", {}) },
                    Modifier.width(600.dp).testTag("row"), tag = "New", problem = problem,
                )
            }
        }
    }

    private val tick get() = compose.onNode(hasContentDescription("Netflix done"))

    @Test fun tick_is_a_checkbox_with_state() {
        row()
        tick.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Off))
            .performClick()
        tick.assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.On))
    }

    // No traversalIndex is set, so TalkBack orders the three stops by position: each starts after the one before.
    @Test fun focus_order_is_text_action_tick() {
        row()
        val text = compose.onNode(hasText("Netflix") and hasText(STEPS)).fetchSemanticsNode().boundsInRoot
        val action = compose.onNodeWithText("Open Netflix").fetchSemanticsNode().boundsInRoot
        val tickBounds = tick.fetchSemanticsNode().boundsInRoot
        assertTrue("action before text: $action $text", comesAfter(action, text))
        assertTrue("tick before action: $tickBounds $action", comesAfter(tickBounds, action))
    }

    @Test fun problem_is_a_polite_live_region() {
        row(problem = PROBLEM)
        compose.onNode(hasText(PROBLEM), useUnmergedTree = true)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    @Test fun targets_are_48dp() {
        row()
        val min = with(compose.density) { SfSizes.minTouchTarget.toPx() }
        for (node in listOf(tick, compose.onNodeWithText("Open Netflix"))) {
            val size = node.fetchSemanticsNode().size
            assertTrue("target $size under 48 dp", size.width >= min && size.height >= min)
        }
    }

    @Test fun font_200_wraps_without_cutting() {
        row(problem = PROBLEM, fontScale = 2f)
        val text = compose.onNode(hasText("Netflix") and hasText(STEPS)).fetchSemanticsNode().boundsInRoot
        assertTrue("tick is not under the text", tick.fetchSemanticsNode().boundsInRoot.top >= text.bottom)
        val rowBounds = compose.onNodeWithTag("row").fetchSemanticsNode().boundsInRoot
        for (s in listOf("Netflix", STEPS, PROBLEM, "New", "Open Netflix")) {
            val node = compose.onNode(hasText(s), useUnmergedTree = true).fetchSemanticsNode()
            val b = node.boundsInRoot
            assertTrue("'$s' $b is outside the row $rowBounds", b.left >= rowBounds.left && b.top >= rowBounds.top && b.right <= rowBounds.right && b.bottom <= rowBounds.bottom)
            val r = layoutOf(node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action)
            assertEquals("'$s' line limit", Int.MAX_VALUE, r.layoutInput.maxLines)
            assertFalse("'$s' cut off at the bottom", r.multiParagraph.didExceedMaxLines || r.size.height < r.multiParagraph.height)
        }
    }

    private fun layoutOf(get: ((MutableList<TextLayoutResult>) -> Boolean)?): TextLayoutResult =
        mutableListOf<TextLayoutResult>().also { get?.invoke(it) }.single()

    private fun comesAfter(next: Rect, prev: Rect) = next.top >= prev.bottom || (next.left >= prev.right && next.top < prev.bottom)
}

private const val STEPS = "Profile icon, top right.\nPick the Kids profile."
private const val PROBLEM = "Kids profile not found"
