package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import com.senalflow.ui.tokens.SfMotion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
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
        val card = compose.onNode(hasText("pausing…", substring = true) and hasStateDescription("Pausing"))
        assertEquals(LiveRegionMode.Polite, card.fetchSemanticsNode().config[SemanticsProperties.LiveRegion])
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

    /** The play button's drawn width in dp [millis] later (after showing [content] with motion on), or null if absent. */
    private fun playWidthAt(millis: Long, content: (@Composable () -> Unit)? = null): Float? {
        if (content != null) {
            compose.mainClock.autoAdvance = false
            set(reduced = false, content)
            compose.mainClock.advanceTimeByFrame()
        }
        compose.mainClock.advanceTimeBy(millis)
        val nodes = compose.onAllNodesWithContentDescription("Play The Sea Explorers on Nate's tablet").fetchSemanticsNodes()
        return nodes.firstOrNull()?.let { with(compose.density) { it.boundsInRoot.width.toDp().value } }
    }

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
}

private const val CARD = "card"
private const val FRAMES = 8 // 8 quarter cycles of 600 ms: just under 5 s
