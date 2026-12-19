package com.senalflow.ui

import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The saved tile badge, the action-less snackbar, the check row's trailing slot and the field's error icon, for TalkBack. */
@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfStateSlotsSemanticsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun set(content: @Composable () -> Unit) = compose.setContent { SfTheme(darkTheme = false, content = content) }

    private fun SemanticsNode.descendants(): List<SemanticsNode> = children.flatMap { listOf(it) + it.descendants() }

    private fun spoken(tag: String) =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().descendants().filter { n -> n.config.any { it.key.name !in TEST_ONLY } }

    @Test fun saved_badge_is_decoration() {
        set { Box(Modifier.testTag("tile")) { SfMediaTile(badge = "47 min", saved = true) } }
        // The merged tree is what TalkBack walks: nothing under the tile, the running time and the check included.
        assertEquals(listOf<String>(), compose.onNodeWithTag("tile").fetchSemanticsNode().descendants()
            .filter { n -> n.config.any { it.key.name !in TEST_ONLY } }.map { it.config.toString() })
    }

    @Test fun snackbar_without_action_offers_only_dismiss() {
        var gone = 0
        set { SfSnackbar("Page added to Bluey", onTimeout = { gone++ }, holdMillis = 4000L) }
        val message = compose.onNodeWithText("Page added to Bluey").fetchSemanticsNode()
        assertEquals(LiveRegionMode.Polite, message.config.getOrNull(SemanticsProperties.LiveRegion))
        assertEquals(listOf("Dismiss"), message.config[SemanticsActions.CustomActions].map { it.label })
        // No action button: nothing in the snackbar is clickable.
        assertEquals(0, compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().size)
        compose.runOnUiThread { message.config[SemanticsActions.CustomActions][0].action() }
        assertEquals(1, gone)
    }

    /** Today a null hold waits for the user; without an action that would be forever, so it falls back to the accessible timeout. */
    @Test fun snackbar_without_action_times_out_with_touch_exploration() {
        shadowOf(compose.activity.getSystemService(AccessibilityManager::class.java)).setTouchExplorationEnabled(true)
        var gone = 0
        compose.mainClock.autoAdvance = false
        set { SfSnackbar("Added to Mia's trip", onTimeout = { gone++ }, holdMillis = SfMotion.UNDO_MILLIS.toLong().sfRecommendedHold()) }
        compose.mainClock.advanceTimeBy(SfMotion.UNDO_MILLIS - 100L)
        assertEquals(0, gone)
        compose.mainClock.advanceTimeBy(200L)
        assertEquals(1, gone)
    }

    @Test fun snackbar_with_action_still_holds_with_touch_exploration() {
        shadowOf(compose.activity.getSystemService(AccessibilityManager::class.java)).setTouchExplorationEnabled(true)
        var gone = 0
        compose.mainClock.autoAdvance = false
        set { SfSnackbar("Bluey deleted", "Undo", {}, { gone++ }, holdMillis = SfMotion.UNDO_MILLIS.toLong().sfRecommendedHold()) }
        compose.mainClock.advanceTimeBy(SfMotion.UNDO_MILLIS * 10L)
        assertEquals(0, gone)
    }

    @Test fun check_row_trailing_is_one_stop_and_toggles() {
        var checked by mutableStateOf(false)
        set { SfCheckRow("Ethan's tablet", checked, { checked = it }, supporting = "Can play", trailing = { SfChip("In the trip") }) }
        // One merged node: TalkBack reads the headline, the supporting line and the chip together, as one checkbox.
        val row = compose.onNodeWithText("Ethan's tablet")
        assertEquals(listOf("Ethan's tablet", "Can play", "In the trip"), row.fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text })
        assertEquals(1, compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().size)
        row.assertIsOff()
        // The chip is part of the click target.
        compose.onNodeWithText("In the trip", useUnmergedTree = true).performClick()
        assertTrue(checked)
        row.assertIsOn()
    }

    @Test fun check_row_trailing_moves_under_the_text_at_large_font() {
        set {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f)) {
                Box(Modifier.width(260.dp)) {
                    SfCheckRow("Ethan's tablet", true, {}, supporting = "Needs internet · in the trip plan", trailing = { SfChip("In the trip") })
                }
            }
        }
        val text = compose.onNodeWithText("Needs internet · in the trip plan", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val chip = compose.onNodeWithText("In the trip", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue("chip $chip under the text $text", chip.top >= text.bottom)
    }

    @Test fun field_error_icon_is_decoration_and_error_is_spoken() {
        set { Box(Modifier.testTag("field")) { SfTextField("x", {}, "Page link", error = "That's the play link.") } }
        val error = compose.onNodeWithText("That's the play link.", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals(LiveRegionMode.Polite, error.config.getOrNull(SemanticsProperties.LiveRegion))
        // The icon adds no node of its own: the words carry the state.
        val images = spoken("field").filter { it.config.getOrNull(SemanticsProperties.Role) != null && it.config.getOrNull(SemanticsProperties.Text) == null }
        assertEquals(listOf<String>(), images.map { it.config.toString() })
    }
}
