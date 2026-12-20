package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing
import kotlin.math.abs
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import com.senalflow.ui.tokens.SfMotion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import org.robolectric.Shadows.shadowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** What TalkBack and a finger get from [SfPlaybackCard]: labelled 48 dp controls, one card node, a polite state line. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfPlaybackCardTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun set(reduced: Boolean = true, content: @Composable () -> Unit) =
        compose.setContent { SfTheme(darkTheme = false, reducedMotion = reduced) { content() } }

    @Test fun ready_exposes_three_controls_with_labels() {
        set { PlaybackSample() }
        for (label in listOf("Back 10 seconds", "Pause The Sea Explorers on Nate's tablet", "Forward 10 seconds")) {
            compose.onNodeWithContentDescription(label).assertHasClickAction().assertHeightIsAtLeast(48.dp)
        }
        // The coral disc itself is 56 dp (CardsSkips), not a 48 dp disc in a 56 dp ring.
        compose.onNodeWithContentDescription("Pause The Sea Explorers on Nate's tablet")
            .assertWidthIsAtLeast(56.dp).assertHeightIsAtLeast(56.dp)
        // The card is one node: name, show and its state.
        compose.onNode(hasText("Nate's tablet", substring = true) and hasStateDescription("Playing")).assertHasClickAction()
    }

    @Test fun problem_hides_controls_and_offers_try_again() {
        var tries = 0
        set { PlaybackSample(OUT_OF_REACH, onTryAgain = { tries++ }) }
        compose.onAllNodesWithContentDescription("Back 10 seconds").assertCountEquals(0)
        compose.onAllNodesWithContentDescription("Pause The Sea Explorers on Nate's tablet").assertCountEquals(0)
        compose.onNodeWithText("Check that it's on and nearby.", substring = true, useUnmergedTree = true).assertExists()
        compose.onNodeWithText("Try again").assertHasClickAction().performClick()
        assertEquals(1, tries)
        compose.onNode(hasStateDescription("Out of reach")).assertExists()
    }

    @Test fun state_line_is_polite_live_region() {
        set { PlaybackSample(PAUSING) }
        val card = compose.onNode(hasText("Nate's tablet", substring = true) and hasStateDescription("Pausing"))
        assertEquals(LiveRegionMode.Polite, card.fetchSemanticsNode().config[SemanticsProperties.LiveRegion])
    }

    // A crossfading show line would give the card two lines mid-fade, and TalkBack reads each in-between text (check 13).
    @Test fun state_change_keeps_one_show_line_in_the_card_text() {
        var state by mutableStateOf<SfPlaybackState>(SfPlaybackState.Ready)
        compose.mainClock.autoAdvance = false
        set(reduced = false) { PlaybackSample(state) }
        compose.mainClock.advanceTimeBy(1_000)
        change { state = PAUSING }
        compose.mainClock.advanceTimeBy(100) // mid-fade
        val text = compose.onNode(hasStateDescription("Pausing")).fetchSemanticsNode().config[SemanticsProperties.Text]
        assertEquals(listOf("The Sea Explorers · Video app"), text.map { it.text }.filter { "Sea Explorers" in it })
    }

    // Right after the parent's own tap failed, the problem interrupts (constraints: assertive only then).
    @Test fun announce_now_makes_the_live_region_assertive() {
        set { PlaybackSample(OUT_OF_REACH, announceNow = true) }
        val card = compose.onNode(hasStateDescription("Out of reach"))
        assertEquals(LiveRegionMode.Assertive, card.fetchSemanticsNode().config[SemanticsProperties.LiveRegion])
    }

    // "Try again" worked: the controls come back from the problem, and the play button still bumps once.
    @Test fun retry_that_works_bumps_play_once() {
        var state by mutableStateOf<SfPlaybackState>(OUT_OF_REACH)
        assertEquals("problem has no button to bump", null, playWidthAt(0) { PlaybackSample(state, playing = false) })
        compose.runOnUiThread { state = PAUSED }
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
        assertTrue("bumping", playWidthAt(SfMotion.POP_MILLIS / 2L)!! > 56f * 1.2f)
        assertEquals("one bump, then still", 56f, playWidthAt(SfMotion.POP_MILLIS.toLong())!!, 0.5f)
    }

    // Like sfBump: a card that is already confirmed when it appears does not bump.
    @Test fun confirmed_on_first_frame_does_not_bump() {
        playWidthAt(0) { PlaybackSample(PAUSED, playing = false) }
        assertEquals(56f, playWidthAt(SfMotion.POP_MILLIS / 2L)!!, 0.5f)
    }

    // Leaving Confirmed mid-bump (a new tap) puts the button back at rest, not frozen part-way.
    @Test fun leaving_confirmed_mid_bump_settles_at_rest() {
        var state by mutableStateOf<SfPlaybackState>(SfPlaybackState.Ready)
        playWidthAt(0) { PlaybackSample(state, playing = false) }
        change { state = PAUSED }
        assertTrue("bumping", playWidthAt(SfMotion.POP_MILLIS / 2L)!! > 56f * 1.2f)
        change { state = SfPlaybackState.Ready }
        assertEquals(56f, playWidthAt(0)!!, 0.5f)
    }

    @Test fun reduced_motion_skips_the_entry_bump() {
        var state by mutableStateOf<SfPlaybackState>(SfPlaybackState.Ready)
        playWidthAt(0, reduced = true) { PlaybackSample(state, playing = false) }
        change { state = PAUSED }
        assertEquals(56f, playWidthAt(SfMotion.POP_MILLIS / 2L)!!, 0.5f)
    }

    private fun change(block: () -> Unit) {
        compose.runOnUiThread(block)
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
    }

    /** The play button's drawn width in dp [millis] later (after showing [content], motion on unless [reduced]), or null if absent. */
    private fun playWidthAt(millis: Long, reduced: Boolean = false, content: (@Composable () -> Unit)? = null): Float? {
        if (content != null) {
            compose.mainClock.autoAdvance = false
            set(reduced, content)
            compose.mainClock.advanceTimeByFrame()
        }
        compose.mainClock.advanceTimeBy(millis)
        val nodes = compose.onAllNodesWithContentDescription("Play The Sea Explorers on Nate's tablet").fetchSemanticsNodes()
        return nodes.firstOrNull()?.let { with(compose.density) { it.boundsInRoot.width.toDp().value } }
    }

    // TalkBack reads the card's text, then its state: a problem title equal to the state would be said twice.
    @Test fun problem_title_equal_to_state_is_said_once() {
        set { PlaybackSample(OUT_OF_REACH) }
        val card = compose.onNode(hasStateDescription("Out of reach")).fetchSemanticsNode()
        val said = card.config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { it.text }
        assertFalse(said.toString(), "Out of reach" in said)
        assertTrue(said.toString(), "Check that it's on and nearby." in said)
    }

    @Test fun problem_title_other_than_state_is_read() {
        set { PlaybackSample(SfPlaybackState.Problem("Not answering", "Check that it's on and nearby.", "Try again")) }
        compose.onNode(hasText("Not answering") and hasStateDescription("Out of reach")).assertExists()
    }

    // Showtrip's "Active" chip on the free tablet's card: part of the card's one node, so TalkBack reads it with the name.
    @Test fun badge_is_read_with_the_card() {
        set { PlaybackSample(badge = "Active") }
        compose.onNode(hasText("Active") and hasText("Nate's tablet") and hasStateDescription("Playing")).assertHasClickAction()
    }

    // The dots' backing hides their overlap; it must fade with the card, not jump to the new tone.
    @Test fun group_dots_backing_fades_with_the_card() {
        var state by mutableStateOf<SfPlaybackState>(SfPlaybackState.Ready)
        var target = Color.Unspecified
        compose.mainClock.autoAdvance = false
        set(reduced = false) {
            target = MaterialTheme.colorScheme.primaryContainer
            PlaybackSample(state, group = listOf("E", "N"), modifier = Modifier.width(360.dp).testTag(CARD))
        }
        compose.mainClock.advanceTimeByFrame()
        change { state = PAUSED }
        compose.mainClock.advanceTimeBy(FADE_PEEK_MILLIS)
        val px = compose.onNodeWithTag(CARD).captureToImage().toPixelMap()
        assertFalse("card still fading", px[px.width / 2, 2].near(target))
        val (top, badge) = with(compose.density) { SfSpacing.m.roundToPx() to SfSizes.tabletBadge.roundToPx() }
        // The dots' row: the card's top padding, one badge high; trimmed so only the badges' insides count.
        val atTarget = (top + badge / 4 until top + badge * 3 / 4).sumOf { y -> (0 until px.width).count { x -> px[x, y].near(target) } }
        assertEquals("pixels at the new tone mid-fade", 0, atTarget)
    }

    // Check 13: the 1 s position tick must not make TalkBack re-read the card's live region.
    @Test fun position_tick_sends_no_accessibility_event_and_keeps_the_card_node() {
        val manager = compose.activity.getSystemService(AccessibilityManager::class.java)
        shadowOf(manager).apply {
            setEnabled(true)
            setTouchExplorationEnabled(true)
            setEnabledAccessibilityServiceList(listOf(AccessibilityServiceInfo()))
        }
        var position by mutableStateOf("3:40")
        set { PlaybackSample(position = { position }) }
        compose.mainClock.advanceTimeBy(TICK_MILLIS)
        val card = compose.onNode(hasText("Nate's tablet", substring = true) and hasStateDescription("Playing"))
        val said = card.said()
        val before = shadowOf(manager).sentAccessibilityEvents.size
        for (next in listOf("3:41", "3:42", "13:43")) {
            change { position = next }
            compose.mainClock.advanceTimeBy(TICK_MILLIS)
        }
        val events = shadowOf(manager).sentAccessibilityEvents.drop(before)
        assertEquals(events.toString(), 0, events.count { it.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED })
        assertEquals("card node after ticks", said, card.said())
    }

    private fun SemanticsNodeInteraction.said() = fetchSemanticsNode().config.associate { it.key.name to it.value.toString() }

    @Test fun skips_false_disables_skips() {
        set { PlaybackSample(skips = false) }
        compose.onNodeWithContentDescription("Back 10 seconds").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Forward 10 seconds").assertIsNotEnabled()
    }

    @Test fun group_dots_are_hidden_from_talkback() {
        set { PlaybackSample(group = listOf("E", "N")) }
        // The merged tree is what TalkBack reads: no badge node, and nothing of theirs in the card's node.
        compose.onAllNodes(hasStateDescription("Can play")).assertCountEquals(0)
        compose.onAllNodesWithContentDescription("E").assertCountEquals(0)
        compose.onAllNodesWithContentDescription("N").assertCountEquals(0)
        compose.onNode(hasText("Ethan + Nate · Started together", substring = true)).assertExists()
    }

    @Test fun reduced_motion_waiting_has_no_infinite_animation() = assertTrue("no halo", frames(PAUSING, reduced = true).still())

    // The test above means something only if a running halo shows in these frames.
    @Test fun waiting_card_loops_with_motion() = assertFalse("halo moving", frames(PAUSING, reduced = false).still())

    // One loop per screen: a ready card stays still, so the waiting one is the only thing moving.
    @Test fun ready_card_is_still() = assertTrue("still", frames(SfPlaybackState.Ready, reduced = false).still())

    /** The card a quarter halo cycle apart over 5 s, with the clock held. */
    private fun frames(state: SfPlaybackState, reduced: Boolean): List<ImageBitmap> {
        compose.mainClock.autoAdvance = false
        set(reduced) { PlaybackSample(state, modifier = Modifier.width(360.dp).testTag(CARD)) }
        return List(FRAMES) {
            compose.mainClock.advanceTimeBy(SfMotion.HALO_MILLIS / 4L)
            compose.onNodeWithTag(CARD).captureToImage()
        }
    }

    private fun List<ImageBitmap>.still() = all { it.same(first()) }

    // An app that reports no position (Prime Video) gets no time and no bar, not a 0:00 that counts up by itself.
    @Test fun no_timeline_drops_the_time_and_bar_but_keeps_the_buttons() {
        set {
            androidx.compose.foundation.layout.Column {
                PlaybackSample(modifier = Modifier.width(360.dp).testTag("with"))
                PlaybackSample(timeline = false, playing = false, modifier = Modifier.width(360.dp).testTag("without"))
            }
        }
        val with = compose.onNodeWithTag("with").fetchSemanticsNode().size.height
        val without = compose.onNodeWithTag("without").fetchSemanticsNode().size.height
        assertTrue("card without a timeline is shorter: $with vs $without", without < with)
        compose.onNodeWithContentDescription("Play The Sea Explorers on Nate's tablet").assertHasClickAction()
    }
}

private const val CARD = "card"
private const val FADE_PEEK_MILLIS = 32L
private const val TICK_MILLIS = 1_000L

private fun Color.near(other: Color) =
    abs(red - other.red) < 0.02f && abs(green - other.green) < 0.02f && abs(blue - other.blue) < 0.02f
private const val FRAMES = 8 // 8 quarter cycles of 600 ms: just under 5 s
