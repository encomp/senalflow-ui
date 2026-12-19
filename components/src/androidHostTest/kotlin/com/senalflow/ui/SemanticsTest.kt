package com.senalflow.ui

import org.junit.Assert.assertTrue
import androidx.compose.ui.text.input.KeyboardCapitalization
import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.focus.onFocusChanged
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Spec 7 "Screen readers": loops are out of the tree, central objects say their state, changes are announced. */
@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SemanticsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun set(content: @Composable () -> Unit) = compose.setContent { SfTheme(darkTheme = false, content = content) }

    private fun SemanticsNode.descendants(): List<SemanticsNode> = children.flatMap { listOf(it) + it.descendants() }

    /** The nodes under [tag] that carry anything for a screen reader (Shape and BackgroundColor are for tests only). */
    private fun spoken(tag: String) =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().descendants().filter { n -> n.config.any { it.key.name !in TEST_ONLY } }

    private fun nodes(matcher: SemanticsMatcher) = compose.onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes()

    @Test fun hold_null_with_touch_exploration() {
        shadowOf(compose.activity.getSystemService(AccessibilityManager::class.java)).setTouchExplorationEnabled(true)
        var hold: Long? = 0L
        set { hold = SfMotion.UNDO_MILLIS.toLong().sfRecommendedHold() }
        compose.waitForIdle()
        assertNull(hold)
    }

    @Test fun hold_is_at_least_undo_millis_without_touch_exploration() {
        var hold: Long? = null
        set { hold = SfMotion.UNDO_MILLIS.toLong().sfRecommendedHold() }
        compose.waitForIdle()
        assertTrue("$hold", hold != null && hold!! >= SfMotion.UNDO_MILLIS)
    }

    @Test fun compact_link_illustration_is_silent_and_short() {
        set { Box(Modifier.width(340.dp)) { Box(Modifier.testTag("compact")) { SfLinkIllustration(listOf(true, false, true), compact = true) } } }
        assertEquals(listOf<String>(), spoken("compact").map { it.config.toString() })
        val size = compose.onNodeWithTag("compact", useUnmergedTree = true).fetchSemanticsNode().size
        with(compose.density) {
            assertTrue("${size.height} px", size.height <= 64.dp.roundToPx())
            assertTrue("${size.width} px", size.width <= 210.dp.roundToPx())
        }
    }

    @Test fun loops_are_out_of_the_tree() {
        set {
            Column {
                Box(Modifier.testTag("dot")) { SfStatusDot(true, contentDescription = "Online") }
                Box(Modifier.testTag("illustration").width(340.dp)) { SfLinkIllustration(listOf(true, false)) }
                Box(Modifier.testTag("line")) { SfLinkLine() }
                Box(Modifier.testTag("bars")) { SfLevelBars(active = true) }
                Box(Modifier.testTag("play")) { SfPlayButton(playing = true, onClick = {}, contentDescription = "Pause") }
                Box(Modifier.testTag("scan")) { SfScanFrame { SfText("QR") } }
                Box(Modifier.testTag("burst")) { SfSuccessBurst() }
                Box(Modifier.testTag("route").width(300.dp)) { SfRouteLine(0.5f, ready = false) }
                Box(Modifier.testTag("arrow")) { SfDownloadArrow(done = false) }
            }
        }
        for (tag in listOf("illustration", "line", "bars", "burst", "route", "arrow")) assertEquals(tag, listOf<String>(), spoken(tag).map { it.config.toString() })
        // The dot keeps its own description, and nothing else.
        assertEquals(listOf(listOf("Online")), spoken("dot").map { it.config.getOrNull(SemanticsProperties.ContentDescription) })
        // The play button and its visible icon; the halo adds nothing.
        val play = spoken("play")
        assertEquals(2, play.size)
        assertTrue(play.any { SemanticsActions.OnClick in it.config })
        assertTrue(play.any { it.config.getOrNull(SemanticsProperties.ContentDescription) == listOf("Pause") })
        // The scanned content stays readable; the line is not there.
        assertEquals(listOf("QR"), spoken("scan").map { it.config[SemanticsProperties.Text].single().text })
    }

    @Test fun tablet_badge_state_descriptions() {
        set {
            Row {
                for (kind in SfBadgeKind.entries) SfTabletBadge("E", kind, "Ethan: $kind")
            }
        }
        val badges = nodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.StateDescription))
        assertEquals(
            listOf("Can play", "App not installed", "Needs internet", "Downloaded", "Check download"),
            badges.map { it.config[SemanticsProperties.StateDescription] },
        )
        // Plan 1's descriptions stay.
        assertEquals(SfBadgeKind.entries.map { listOf("Ethan: $it") }, badges.map { it.config[SemanticsProperties.ContentDescription] })
    }

    @Test fun snackbar_live_region_and_undo_action() {
        var undone = 0
        var dismissed = 0
        set { SfSnackbar("Moon Bakery deleted", "Undo", { undone++ }, { dismissed++ }, holdMillis = null) }
        // The merged tree is what TalkBack walks: the message is a focus stop of its own and carries both actions.
        val message = compose.onNodeWithText("Moon Bakery deleted").fetchSemanticsNode()
        assertEquals(LiveRegionMode.Polite, message.config.getOrNull(SemanticsProperties.LiveRegion))
        val actions = message.config[SemanticsActions.CustomActions]
        assertEquals(listOf("Undo", "Dismiss"), actions.map { it.label })
        compose.runOnUiThread { actions[0].action() }
        assertEquals(1, undone)
        compose.runOnUiThread { actions[1].action() }
        assertEquals(1, dismissed)
        compose.runOnUiThread { message.config[SemanticsActions.Dismiss].action!!() }
        assertEquals(2, dismissed)
        // The visible Undo stays a button of its own.
        val button = compose.onNode(hasText("Undo") and hasClickAction()).fetchSemanticsNode()
        assertEquals(Role.Button, button.config.getOrNull(SemanticsProperties.Role))
        compose.onNode(hasText("Undo") and hasClickAction()).performClick()
        assertEquals(2, undone)
    }

    @Test fun link_badge_state_description() {
        var linked by mutableStateOf(false)
        set { Box(Modifier.testTag("badge")) { SfLinkBadge(linked) } }
        fun state() = spoken("badge").map { it.config.getOrNull(SemanticsProperties.StateDescription) }
        assertEquals(listOf("Looking for the phone"), state())
        linked = true
        compose.waitForIdle()
        assertEquals(listOf("Linked"), state())
    }

    @Test fun nav_ring_state_description() {
        set {
            SfNavBar(
                listOf(SfNavItem("Shows", SfIcon.Shows), SfNavItem("Trip", SfIcon.Trip, progress = 2 / 3f, stateDescription = "2 of 3 tablets ready")),
                0, {}, rail = false,
            )
        }
        val tabs = nodes(SemanticsMatcher("is a tab") { it.config.getOrNull(SemanticsProperties.Role) == Role.Tab })
        assertEquals(listOf(null, "2 of 3 tablets ready"), tabs.map { it.config.getOrNull(SemanticsProperties.StateDescription) })
    }

    // Spec 7: a failed save or rename is spoken once, politely, when its message appears under the field.
    @Test fun text_field_error_live_region() {
        var error by mutableStateOf<String?>(null)
        set { SfTextField("Moon", {}, "Name", error = error) }
        error = "That name is too long"
        compose.waitForIdle()
        val text = compose.onNodeWithText("That name is too long", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals(LiveRegionMode.Polite, generateSequence(text) { it.parent }.firstNotNullOfOrNull { it.config.getOrNull(SemanticsProperties.LiveRegion) })
    }

    @Test fun text_field_done_runs_onDone() {
        var done = 0
        set {
            Column {
                SfTextField("a", {}, "With", Modifier.testTag("with"), onDone = { done++ })
                SfTextField("b", {}, "Without", Modifier.testTag("without"))
            }
        }
        compose.onNodeWithTag("with").performImeAction()
        assertEquals(1, done)
        assertEquals(ImeAction.Done, compose.onNodeWithTag("with").fetchSemanticsNode().config.getOrNull(SemanticsProperties.ImeAction))
        assertEquals(ImeAction.Default, compose.onNodeWithTag("without").fetchSemanticsNode().config.getOrNull(SemanticsProperties.ImeAction))
    }

    // The keyboard gets the field's capitalization (Words for a name); left out, it asks for none, as before.
    @Test fun text_field_capitalization_reaches_the_keyboard() {
        lateinit var view: android.view.View
        set {
            view = androidx.compose.ui.platform.LocalView.current
            Column {
                SfTextField("", {}, "Name", Modifier.testTag("words"), capitalization = KeyboardCapitalization.Words)
                SfTextField("", {}, "Plain", Modifier.testTag("plain"))
            }
        }
        fun inputType(tag: String): Int {
            compose.onNodeWithTag(tag).performClick()
            compose.waitForIdle()
            return android.view.inputmethod.EditorInfo().also { compose.runOnIdle { view.onCreateInputConnection(it) } }.inputType
        }
        assertTrue(inputType("words") and android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS != 0)
        assertEquals(0, inputType("plain") and android.text.InputType.TYPE_MASK_FLAGS and android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS)
    }

    @Test fun done_runs_callback_and_hides_keyboard() {
        var done = 0
        var hidden = 0
        val keyboard = object : SoftwareKeyboardController {
            override fun show() {}
            override fun hide() { hidden++ }
        }
        compose.setContent {
            CompositionLocalProvider(LocalSoftwareKeyboardController provides keyboard) {
                SfTheme(darkTheme = false) { SfTextField("a", {}, "With", Modifier.testTag("with"), onDone = { done++ }) }
            }
        }
        compose.onNodeWithTag("with").performClick().assertIsFocused()
        compose.onNodeWithTag("with").performImeAction()
        assertEquals(1, done)
        assertEquals(1, hidden)
        compose.onNodeWithTag("with").assertIsNotFocused()
    }

    // Off touch mode (keys typed) Android gives focus straight back to the first focusable after clearFocus; on a screen whose
    // first focusable is this field that reopened the keyboard (Showtrip #74).
    @Test @Config(sdk = [30, 34]) fun done_with_keys_closes_keyboard() {
        lateinit var mode: InputModeManager
        var focusGains = 0
        var done = 0
        set {
            mode = LocalInputModeManager.current
            SfTextField("a", {}, "With", Modifier.testTag("with").onFocusChanged { if (it.isFocused) focusGains++ }, onDone = { done++ })
        }
        compose.onNodeWithTag("with").performClick()
        compose.runOnUiThread { mode.requestInputMode(InputMode.Keyboard) } // as after typing on a hardware keyboard or with adb input
        val imm = shadowOf(compose.activity.getSystemService(InputMethodManager::class.java))
        compose.onNodeWithTag("with").performImeAction()
        compose.waitForIdle()
        assertEquals(1, done)
        assertFalse(imm.isSoftInputVisible)
        assertEquals(1, focusGains) // focus did not leave and come back
    }

    @Test fun warning_card_live_region() {
        set {
            SfCard(Modifier.testTag("card").size(300.dp, 100.dp), tone = SfCardTone.Warning, liveRegion = LiveRegionMode.Polite) {
                SfText("Spare tablet is out of reach.")
            }
        }
        val card = compose.onNodeWithTag("card", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals(LiveRegionMode.Polite, card.config.getOrNull(SemanticsProperties.LiveRegion))
    }

    @Test fun sync_line_state_description_dots_cleared() {
        set {
            SfSyncLine(
                listOf(SfSyncDot("e", "E", 0.18f, SfSyncDotState.Waiting), SfSyncDot("n", "N", 0.54f, SfSyncDotState.Dropped)),
                listOf("Start", "End"), pulse = 0, stateDescription = "Lining up", modifier = Modifier.testTag("sync").width(300.dp),
            )
        }
        // What TalkBack focuses: one merged card that says its state and the labels; the dots' letters are cleared.
        val card = compose.onNodeWithTag("sync").fetchSemanticsNode()
        assertEquals("Lining up", card.config.getOrNull(SemanticsProperties.StateDescription))
        assertEquals(listOf("Start", "End"), card.config.getOrNull(SemanticsProperties.Text)?.map { it.text })
        assertNull(card.config.getOrNull(SemanticsProperties.ContentDescription))
        assertTrue("nothing else to focus inside", card.children.isEmpty())
    }

    @Test fun play_button_count_not_read() {
        set { SfPlayButton(playing = false, onClick = {}, contentDescription = "Pause all", count = 2, still = true) }
        assertTrue("no node reads 2", nodes(hasText("2")).isEmpty())
        assertEquals(1, nodes(SemanticsMatcher("says Pause all") { it.config.getOrNull(SemanticsProperties.ContentDescription) == listOf("Pause all") }).size)
    }

    @Test fun pro_star_state_description() {
        var state by mutableStateOf(SfProStarState.Idle)
        set { Box(Modifier.testTag("star")) { SfProStar(state, if (state == SfProStarState.Owned) "Pro" else "Not bought") } }
        // One node says the state; the star icon inside is cleared.
        fun said() = spoken("star").map { it.config.getOrNull(SemanticsProperties.StateDescription) to it.config.getOrNull(SemanticsProperties.ContentDescription) }
        assertEquals(listOf("Not bought" to null), said())
        state = SfProStarState.Owned
        compose.waitForIdle()
        assertEquals(listOf("Pro" to null), said())
    }

    @Test fun chip_leading_icon_is_decorative() {
        set { Box(Modifier.testTag("chip")) { SfChip("Needs Pro", leading = SfIcon.Star) } }
        // The text says it all: nothing but the text is read (the pill's Surface adds only its container node).
        val nodes = spoken("chip")
        assertEquals(listOf("Needs Pro"), nodes.mapNotNull { n -> n.config.getOrNull(SemanticsProperties.Text) }.flatten().map { it.text })
        assertTrue(nodes.none { SemanticsProperties.ContentDescription in it.config || SemanticsProperties.Role in it.config })
    }
}

internal val TEST_ONLY = setOf("Shape", "BackgroundColor", "TestTag")
