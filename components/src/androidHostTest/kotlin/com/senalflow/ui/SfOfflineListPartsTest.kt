package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.senalflow.ui.testing.captureStill
import com.senalflow.ui.tokens.SfSpacing
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Task 6s: sfVerticalScroll, SfIcon.OpenIn, SfPlayOnce(inherit = false), SfListItem button role, sfExit fold. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfOfflineListPartsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    // ---- icon and button goldens
    @Test fun sfIcons_openIn_light() = captureStill("screenshots/sfIcons_openIn_light.png") { SfTheme(false) { OnBg { OpenInSample() } } }
    @Test fun sfIcons_openIn_dark() = captureStill("screenshots/sfIcons_openIn_dark.png") { SfTheme(true) { OnBg { OpenInSample() } } }
    @Test fun sfButton_openIn_light() = captureStill("screenshots/sfButton_openIn_light.png") {
        SfTheme(false) { OnBg { SfButton("Open Netflix", {}, Modifier.width(240.dp), icon = SfIcon.OpenIn) } }
    }

    // ---- sfVerticalScroll
    private lateinit var scroll: ScrollState
    private lateinit var scope: CoroutineScope

    private fun scrollColumn(reduced: Boolean = false, dark: Boolean = false) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(darkTheme = dark, reducedMotion = reduced) {
                scroll = rememberScrollState()
                scope = rememberCoroutineScope()
                Surface(Modifier.testTag("box").size(100.dp, 120.dp), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.sfVerticalScroll(scroll)) { repeat(10) { Box(Modifier.fillMaxWidth().height(40.dp).background(Color.Red)) } }
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    private fun scrollTo(fraction: Float) {
        compose.runOnIdle { runBlocking { scroll.scrollTo((scroll.maxValue * fraction).toInt()) } }
        compose.mainClock.advanceTimeByFrame()
    }

    /** Holds a scroll "in progress" until [release]. */
    private fun hold(): CompletableDeferred<Unit> {
        val gate = CompletableDeferred<Unit>()
        compose.runOnIdle { scope.launch { scroll.scroll { gate.await() } } }
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
        return gate
    }

    private fun release(gate: CompletableDeferred<Unit>) {
        gate.complete(Unit)
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
    }

    private fun px(xDp: Int, yDp: Int): Color {
        val d = compose.density.density
        return compose.onNodeWithTag("box").captureToImage().toPixelMap()[(xDp * d).toInt(), (yDp * d).toInt()]
    }

    @Test fun scroll_golden_top() { scrollColumn(); compose.onNodeWithTag("box").captureRoboImage("screenshots/sfVerticalScroll_top.png") }
    @Test fun scroll_golden_middle() { scrollColumn(); scrollTo(0.5f); compose.onNodeWithTag("box").captureRoboImage("screenshots/sfVerticalScroll_middle.png") }
    @Test fun scroll_golden_middle_dark() { scrollColumn(dark = true); scrollTo(0.5f); compose.onNodeWithTag("box").captureRoboImage("screenshots/sfVerticalScroll_middle_dark.png") }
    @Test fun scroll_golden_bottom() { scrollColumn(); scrollTo(1f); compose.onNodeWithTag("box").captureRoboImage("screenshots/sfVerticalScroll_bottom.png") }

    @Test fun scroll_fades_only_edges_that_can_scroll() {
        scrollColumn()
        assertEquals("top at rest: no fade", Color.Red, px(50, 1))
        assertNotEquals("bottom can scroll: fades", Color.Red, px(50, 119))
        scrollTo(0.5f)
        assertNotEquals(Color.Red, px(50, 1))
        assertNotEquals(Color.Red, px(50, 119))
        assertEquals("middle of the view is untouched", Color.Red, px(50, 60))
        scrollTo(1f)
        assertNotEquals(Color.Red, px(50, 1))
        assertEquals("bottom at rest: no fade", Color.Red, px(50, 119))
    }

    @Test fun scroll_thumb_shows_while_scrolling_and_fades_after() {
        scrollColumn()
        scrollTo(0.5f)
        assertEquals("no thumb at rest", Color.Red, px(94, 60))
        val gate = hold()
        assertNotEquals("thumb while scrolling", Color.Red, px(94, 60))
        release(gate)
        compose.mainClock.advanceTimeBy(150)
        val mid = px(94, 60)
        assertNotEquals("still fading at 150 ms", Color.Red, mid)
        compose.mainClock.advanceTimeBy(300)
        assertEquals("gone after 300 ms", Color.Red, px(94, 60))
    }

    @Test fun scroll_thumb_reduced_motion_vanishes_at_once_and_edge_fade_stays() {
        scrollColumn(reduced = true)
        scrollTo(0.5f)
        val gate = hold()
        assertNotEquals(Color.Red, px(94, 60))
        release(gate)
        assertEquals("no fade animation", Color.Red, px(94, 60))
        assertNotEquals("edge fade is state", Color.Red, px(50, 1))
    }

    // ---- SfPlayOnce(inherit = false)
    private var late by mutableStateOf(false)

    private fun lateArrival(inherit: Boolean) {
        late = false
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(darkTheme = false, reducedMotion = false) {
                SfPlayOnce("screen") {
                    if (late) SfPlayOnce("rows", inherit = inherit) { Box(Modifier.sfEnter()) { Box(Modifier.testTag("row").size(40.dp)) } }
                }
            }
        }
        compose.mainClock.advanceTimeBy(100) // the screen has played
        compose.runOnUiThread { late = true }
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeBy(100)
    }

    private fun rowTop() = compose.onNodeWithTag("row").fetchSemanticsNode().boundsInRoot.top

    @Test fun play_once_inherit_false_plays_inside_a_played_screen() {
        lateArrival(inherit = false)
        val mid = rowTop()
        compose.mainClock.advanceTimeBy(600)
        assertTrue("rising: mid $mid below rest ${rowTop()}", mid > rowTop())
    }

    @Test fun play_once_default_still_inherits_played() {
        lateArrival(inherit = true)
        val mid = rowTop()
        compose.mainClock.advanceTimeBy(600)
        assertEquals(mid, rowTop(), 0f)
    }

    // ---- SfListItem button role and click label
    @Test fun list_item_clickable_is_a_button_with_label() {
        compose.setContent { SfTheme(false) { SfListItem("Netflix", Modifier.testTag("row"), supporting = "2 shows", onClick = {}, onClickLabel = "Show the shows") } }
        val c = compose.onNodeWithTag("row").fetchSemanticsNode().config
        assertEquals(Role.Button, c.getOrNull(SemanticsProperties.Role))
        assertEquals("Show the shows", c.getOrNull(SemanticsActions.OnClick)?.label)
        assertTrue(c.getOrNull(SemanticsActions.OnClick)?.action?.invoke() == true)
    }

    @Test fun list_item_plain_has_no_role_and_no_click() {
        compose.setContent { SfTheme(false) { SfListItem("Netflix", Modifier.testTag("row")) } }
        val c = compose.onNodeWithTag("row").fetchSemanticsNode().config
        assertNull(c.getOrNull(SemanticsProperties.Role))
        assertNull(c.getOrNull(SemanticsActions.OnClick))
    }

    // ---- sfExit fold
    private val sizesAfterRemoval = mutableListOf<Int>()
    private val keys = mutableStateListOf("a", "b", "c")
    private var leaving by mutableStateOf<String?>(null)

    private fun foldList(reduced: Boolean) {
        keys.clear(); keys.addAll(listOf("a", "b", "c")); leaving = null
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(darkTheme = false, reducedMotion = reduced) {
                Column {
                    keys.toList().forEach { k ->
                        Box(Modifier.testTag(k).fillMaxWidth().layout { m, c -> m.measure(c).let { p -> if (keys.size == 2) sizesAfterRemoval += p.height; layout(p.width, p.height) { p.place(0, 0) } } }.sfExit(leaving == k, fold = true) { keys.remove(k) }) { Box(Modifier.fillMaxWidth().height(50.dp).background(Color.Red)) }
                    }
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    private fun leave(k: String) {
        compose.runOnUiThread { leaving = k }
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
    }

    private fun top(k: String) = compose.onNodeWithTag(k).fetchSemanticsNode().boundsInRoot.top
    private fun h(k: String) = compose.onNodeWithTag(k).fetchSemanticsNode().boundsInRoot.height

    @Test fun fold_collapses_over_260_ms_then_item_is_gone_and_gap_closed() {
        foldList(reduced = false)
        val full = h("b")
        val cTop = top("c")
        leave("b")
        compose.mainClock.advanceTimeBy(130)
        assertTrue("folding: ${h("b")} of $full", h("b") in 1f..(full - 1f))
        assertTrue("list closes the gap as it folds", top("c") < cTop)
        compose.mainClock.advanceTimeBy(200)
        compose.onNodeWithTag("b").assertDoesNotExist()
        assertEquals(cTop - full, top("c"), 0.5f)
    }

    // An unkeyed Column hands b's slot (and its finished progress) to c: c must not be laid out collapsed, even for a frame.
    @Test fun fold_unkeyed_next_item_is_never_collapsed() {
        foldList(reduced = false)
        leave("b")
        while (keys.size == 3) compose.mainClock.advanceTimeByFrame()
        repeat(4) { compose.mainClock.advanceTimeByFrame() }
        assertTrue("laid out collapsed after removal: $sizesAfterRemoval", sizesAfterRemoval.isNotEmpty() && sizesAfterRemoval.all { it > 0 })
    }

    @Test fun fold_reduced_motion_is_gone_at_once() {
        foldList(reduced = true)
        leave("b")
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithTag("b").assertDoesNotExist()
    }
}

@Composable
private fun OnBg(content: @Composable () -> Unit) =
    Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.padding(SfSpacing.m)) { content() } }

@Composable
private fun OpenInSample() = Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
    SfIconImage(SfIcon.OpenIn, null, Modifier.size(48.dp))
    SfIconImage(SfIcon.OpenIn, null)
}
