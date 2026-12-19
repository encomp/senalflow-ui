package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Motion at fixed clock times: the clock only moves when the test advances it. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class MotionTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show(reduced: Boolean = false, content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(darkTheme = false, reducedMotion = reduced) {
                Surface(Modifier.testTag(TAG), color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.padding(SfSpacing.xl)) { content() }
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    /** A state change from outside, applied before the next frame. */
    private fun change(block: () -> Unit) {
        compose.runOnUiThread(block)
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
    }

    private fun at(millis: Long, name: String? = null): ImageBitmap {
        compose.mainClock.advanceTimeBy(millis)
        if (name != null) compose.onNodeWithTag(TAG).captureRoboImage("screenshots/motion_$name.png")
        return compose.onNodeWithTag(TAG).captureToImage()
    }

    /** Draws one gated loop; returns a reader of the value last seen in draw. */
    private fun gated(reduced: Boolean = false, active: Boolean = true, y: Int = 0): () -> Float {
        var seen = -2f
        show(reduced) {
            val gate = rememberSfLoopGate()
            val v = gate.loop(SfMotion.breathe, rest = -1f, active = active)
            Box(Modifier.offset(y = y.dp).then(gate.modifier).size(40.dp).drawBehind { seen = v.value })
        }
        return { seen }
    }

    @Test fun played_is_false_then_true_inside_play_once() {
        var played = emptyList<Boolean>()
        show { SfPlayOnce(Unit) { played = played + sfPlayed() } }
        compose.mainClock.advanceTimeByFrame()
        assertEquals(listOf(false, true), played.distinct())
    }

    @Test fun gate_runs_loop_on_screen() {
        val seen = gated()
        at(700)
        assertTrue("running: in 0..1, off rest", seen() in 0f..1f)
    }

    @Test fun gate_stops_loop_off_screen() {
        val seen = gated(y = 10_000)
        at(700)
        assertEquals(-1f, seen(), 0f)
    }

    @Test fun gate_stops_loop_under_reduced_motion() {
        val seen = gated(reduced = true)
        at(700)
        assertEquals(-1f, seen(), 0f)
    }

    @Test fun gate_stops_loop_when_inactive() {
        val seen = gated(active = false)
        at(700)
        assertEquals(-1f, seen(), 0f)
    }

    @Test fun link_dots_travel_to_linked_tablets() {
        show { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(true, false)) } }
        val early = at(300, "link_dots_300ms")
        val later = at(600, "link_dots_900ms")
        assertFalse("dots moved", early.same(later))
    }

    @Test fun link_dots_stay_off_unlinked_tablets() {
        show { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(false)) } }
        assertTrue(at(300).same(at(600)))
    }

    @Test fun play_button_breathes_while_paused() {
        show { SfPlayButton(playing = false, onClick = {}, contentDescription = "Play") }
        val rest = at(0)
        val peak = at(1400, "play_breathe_1400ms")
        assertFalse("button grew", rest.same(peak))
    }

    @Test
    @Config(qualifiers = "w411dp-h800dp-xxhdpi")
    fun empty_tile_breathes_only_when_motion_allowed() {
        var reduced by mutableStateOf(true)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(darkTheme = false, reducedMotion = reduced) {
                Surface(Modifier.testTag(TAG), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.padding(SfSpacing.l), verticalArrangement = Arrangement.spacedBy(SfSpacing.l)) {
                        Box(Modifier.testTag("breathing").padding(SfSpacing.m).width(180.dp)) { SfEmptyTile() }
                        Box(Modifier.testTag("outline").padding(SfSpacing.m).width(180.dp)) { SfEmptyTile(breathing = false) }
                    }
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        fun frame(tag: String) = compose.onNodeWithTag(tag).captureToImage()
        val still = frame("breathing")
        compose.mainClock.advanceTimeBy(1400)
        assertTrue("still under reduced motion", still.same(frame("breathing")))
        change { reduced = false }
        val start = frame("breathing")
        val outline = frame("outline")
        compose.mainClock.advanceTimeBy(1400)
        compose.onNodeWithTag(TAG).captureRoboImage("screenshots/motion_empty_tile_breathe_1400ms.png")
        assertFalse("swells with motion on", start.same(frame("breathing")))
        assertTrue("breathing = false stays still", outline.same(frame("outline")))
    }

    @Test fun play_button_halo_while_playing() {
        show { SfPlayButton(playing = true, onClick = {}, contentDescription = "Pause") }
        val a = at(600, "play_halo_600ms")
        assertFalse("halo moved", a.same(at(600)))
    }

    @Test fun skip_press_shrinks_and_turns_in_160ms() {
        show { SfSkipButton(SfSkipDirection.Forward, {}, "Forward 10 seconds") }
        val rest = at(0)
        compose.onNodeWithContentDescription("Forward 10 seconds").performTouchInput { down(center) }
        val mid = at(80, "skip_press_80ms")
        val held = at(160, "skip_press_held")
        assertFalse("pressing", rest.same(mid))
        assertFalse("still moving at 80 ms", mid.same(held))
        assertTrue("settled after 160 ms", held.same(at(200)))
    }

    @Test fun level_bars_still_under_reduced_motion() {
        show(reduced = true) { SfLevelBars(active = true) }
        assertTrue(at(100).same(at(400)))
    }

    @Test fun level_bars_still_while_active_and_still() {
        show { SfLevelBars(active = true, still = true) }
        assertTrue(at(100).same(at(400)))
    }

    @Test fun level_bars_move_while_active() {
        show { SfLevelBars(active = true) }
        assertFalse(at(100).same(at(300, "level_bars_400ms")))
    }

    @Test fun progress_arc_grows_from_twelve_oclock() {
        var progress by mutableStateOf(0.25f)
        show { SfPlayButton(playing = true, onClick = {}, contentDescription = "Pause", progress = progress, enabled = false) }
        val quarter = at(0)
        change { progress = 0.5f }
        assertFalse("the arc follows progress", quarter.same(at(0, "progress_half")))
    }

    @Test fun crossfade_fades_between_states() {
        var on by mutableStateOf(false)
        show { SfCrossfade(on) { Box(Modifier.size(60.dp).background(if (it) Color.Red else Color.Blue)) } }
        change { on = true }
        val mid = at(60, "crossfade_60ms")
        assertFalse("still fading", mid.same(at(1000)))
    }

    @Test fun crossfade_jumps_under_reduced_motion() {
        var on by mutableStateOf(false)
        show(reduced = true) { SfCrossfade(on) { Box(Modifier.size(60.dp).background(if (it) Color.Red else Color.Blue)) } }
        change { on = true }
        val next = at(16)
        assertTrue("reduced motion swaps at once", next.same(at(1000)))
    }

    @Test fun status_dot_pings_when_online() {
        show { SfStatusDot(true, contentDescription = "Online") }
        assertFalse(at(100).same(at(500, "status_ping_600ms")))
    }

    @Test fun play_icon_jumps_under_reduced_motion() {
        var playing by mutableStateOf(false)
        show(reduced = true) { SfPlayButton(playing = playing, onClick = {}, contentDescription = "Play") }
        change { playing = true }
        val next = at(32)
        assertTrue("reduced motion jumps to the pause icon", next.same(at(1000)))
    }

    @Test fun play_icon_turns_while_swapping() {
        var playing by mutableStateOf(true)
        show { SfPlayButton(playing = playing, onClick = {}, contentDescription = "Pause", enabled = false) }
        change { playing = false }
        val mid = at(100, "play_swap_100ms")
        assertFalse("still turning", mid.same(at(1000)))
    }

    @Test fun new_link_draws_in_then_dots_start() {
        var linkingIn by mutableStateOf(emptySet<Int>())
        show { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(true), linkingIn = linkingIn) } }
        change { linkingIn = setOf(0) }
        at(200, "link_in_200ms")
        at(300, "link_in_500ms")
        at(1000, "link_in_1500ms")
    }

    // R2/R8 (showtrip Pair): a line that snapped shut morphs once, then holds still: no travelling dots.
    @Test fun snapped_line_morphs_once_then_holds() {
        show { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(true), snapped = setOf(0)) } }
        val mid = at(350, "link_snap_350ms")
        val done = at(1500, "link_snap_1500ms")
        assertFalse("the line morphs", mid.same(done))
        assertTrue("then holds still", done.same(at(2100)))
    }

    @Test fun status_dot_still_when_not_live() {
        show { SfStatusDot(true, contentDescription = "Online", live = false) }
        assertTrue(at(100).same(at(2200)))
    }

    @Test fun link_dots_still_when_not_moving() {
        show { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(true, false), moving = false) } }
        assertTrue(at(300).same(at(600)))
    }

    @Test fun scan_line_off_when_not_scanning() {
        show { SfScanFrame(scanning = false) { Box(Modifier.width(120.dp).padding(60.dp)) } }
        assertTrue(at(200).same(at(1000)))
    }

    @Test fun text_field_no_shake_when_off() {
        var error by mutableStateOf<String?>(null)
        show { SfTextField("K7QPM", {}, "Code from your phone", error = error, shake = false) }
        change { error = "That code doesn't match." }
        val xs = listOf(80L, 100L, 100L, 100L).map { inkLeftOfLastLine(at(it)) }
        assertTrue("error text stays at x=${xs[0]}: $xs", xs.all { it == xs[0] })
    }

    @Test fun success_burst_has_no_confetti() {
        show { Box(Modifier.padding(80.dp, 110.dp).testTag("b")) { SfSuccessBurst() } }
        val frame = at(1000).toPixelMap()
        val root = compose.onNodeWithTag(TAG).fetchSemanticsNode().boundsInRoot
        val b = compose.onNodeWithTag("b").fetchSemanticsNode().boundsInRoot
        val c = androidx.compose.ui.geometry.Offset((b.center.x - root.left), (b.center.y - root.top))
        // At 1000 ms the ring (900 ms) is gone and the old confetti was still in flight: only the badge may draw.
        val limit = b.width / 2 + 4
        val bg = frame[0, 0]
        var far = 0
        for (x in 0 until frame.width) for (y in 0 until frame.height) {
            if (frame[x, y] != bg && kotlin.math.hypot(x - c.x, y - c.y) > limit) far++
        }
        assertTrue("nothing outside the badge ($far px)", far == 0)
    }

    @Test fun success_burst_plays_once() {
        show { Box(Modifier.padding(80.dp, 110.dp)) { SfSuccessBurst() } }
        val a = at(150, "success_150ms")
        val b = at(350, "success_500ms")
        val end = at(1000, "success_end")
        assertFalse(a.same(b))
        assertTrue("still once done", end.same(at(1000)))
    }

    @Test fun wrong_entry_shakes_the_error() {
        var error by mutableStateOf<String?>(null)
        show { SfTextField("K7QPM", {}, "Code from your phone", error = error) }
        change { error = "That code doesn't match." }
        val shaking = at(80, "shake_80ms")
        assertFalse("still once done", shaking.same(at(1000)))
    }

    @Test fun scan_line_glides_over_the_frame() {
        show { SfScanFrame { Box(Modifier.width(120.dp).padding(60.dp)) } }
        assertFalse(at(200, "scan_200ms").same(at(1000, "scan_1200ms")))
    }

    @Test
    @Config(qualifiers = "w411dp-h1200dp-xxhdpi")
    fun reduced_motion_stops_every_loop() {
        // Each loop in its own tagged box, all on screen. Reduced: nothing moves. Then motion on: each one moves, so the
        // boxes do show their loop.
        val loops: List<Pair<String, @Composable () -> Unit>> = listOf(
            "dots" to { Box(Modifier.width(340.dp)) { SfLinkIllustration(listOf(true, true)) } },
            "breathe" to { SfPlayButton(playing = false, onClick = {}, contentDescription = "Play") },
            "halo" to { SfPlayButton(playing = true, onClick = {}, contentDescription = "Pause") },
            "ping" to { SfStatusDot(true, contentDescription = "Online") },
            "scan" to { SfScanFrame { Box(Modifier.width(120.dp).padding(40.dp)) } },
            "line" to { SfLinkLine() },
            "bars" to { SfLevelBars(active = true) },
        )
        var reduced by mutableStateOf(true)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(darkTheme = false, reducedMotion = reduced) {
                Surface(Modifier.testTag(TAG), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.padding(SfSpacing.l), verticalArrangement = Arrangement.spacedBy(SfSpacing.l)) {
                        loops.forEach { (name, loop) -> Box(Modifier.testTag(name).padding(SfSpacing.m)) { loop() } }
                    }
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        fun frames() = loops.associate { (name, _) -> name to compose.onNodeWithTag(name).captureToImage() }
        val still = frames()
        at(900, "reduced_0ms")
        val later = frames()
        loops.forEach { (name, _) -> assertTrue("$name stays still", still.getValue(name).same(later.getValue(name))) }

        change { reduced = false }
        val a = run { compose.mainClock.advanceTimeBy(300); frames() }
        val b = run { compose.mainClock.advanceTimeBy(500); frames() }
        compose.onNodeWithTag(TAG).captureRoboImage("screenshots/motion_reduced_off_800ms.png")
        loops.forEach { (name, _) -> assertFalse("$name moves with motion on", a.getValue(name).same(b.getValue(name))) }
    }

    @Test fun entering_item_is_hidden_from_its_first_frame() {
        var shown by mutableStateOf(false)
        show { Box(Modifier.size(60.dp)) { if (shown) Box(Modifier.size(60.dp).sfEnter().background(Color.Red)) } }
        val empty = at(0)
        change { shown = true }
        assertTrue("first frame is the from state", empty.same(at(0)))
        assertFalse("then it rises in", empty.same(at(600)))
    }

    @Test fun rise_uses_arrive_millis() {
        show { Box(Modifier.size(60.dp)) { Box(Modifier.size(60.dp).sfEnter().background(Color.Red)) } }
        val early = at(300)
        val end = at(60) // 360 ms
        assertFalse("not in before 300 ms", early.same(end))
        assertTrue("fully in at 360 ms", end.same(at(200)))
    }

    @Test fun morph_uses_morph_millis() {
        val first = morph(0f)
        assertTrue("scale 0.42 at 0 ms", first.scale == 0.42f && first.alpha == 0f)
        val last = morph(1f)
        assertTrue("1 at 700 ms", last.scale == 1f && last.alpha == 1f)
        show { Box(Modifier.size(60.dp)) { Box(Modifier.size(60.dp).sfEnter(kind = SfEnter.Morph).background(Color.Red)) } }
        val mid = at(350)
        val end = at(350) // 700 ms
        assertFalse("still growing at 350 ms", mid.same(end))
        assertTrue("settled at 700 ms", end.same(at(200)))
    }

    @Test fun rows_enter_at_the_board_times() {
        show {
            Box(Modifier.size(60.dp)) { Box(Modifier.size(60.dp).sfEnter(order = 2).background(Color.Red)) }
        }
        val empty = at(0)
        assertTrue("order 2 waits 200 ms", empty.same(at(190)))
        assertFalse("then rises", empty.same(at(60)))
    }

    @Test fun check_draws_itself_after_a_beat() {
        show { SfDrawnCheck(Modifier.size(48.dp), tint = Color.Black) }
        val empty = at(0)
        assertTrue("waits 120 ms", empty.same(at(100)))
        val mid = at(200, "check_draw_300ms")
        assertFalse(empty.same(mid))
        val end = at(600, "check_draw_end")
        assertFalse(mid.same(end))
        assertTrue(end.same(at(500)))
    }

    @Test fun burst_draws_past_its_card() {
        // Inside a rising sfEnter too, as on the tablet: its fading layer must not clip what draws past the card.
        show { Box(Modifier.padding(80.dp, 110.dp)) { SfCard(Modifier.testTag("card").sfEnter()) { SfSuccessBurst() } } }
        val frame = at(300, "success_in_card_300ms").toPixelMap()
        val root = compose.onNodeWithTag(TAG).fetchSemanticsNode().boundsInRoot
        val card = compose.onNodeWithTag("card").fetchSemanticsNode().boundsInRoot
        val background = frame[0, 0]
        val above = (card.left - root.left).toInt() until (card.right - root.left).toInt()
        val band = ((card.top - root.top).toInt() - 40).coerceAtLeast(0) until (card.top - root.top).toInt() - 2
        assertTrue("ring above the card", above.any { x -> band.any { y -> frame[x, y] != background } })
        at(200, "success_in_card_500ms")
    }

    @Test fun played_motion_shows_its_end_after_recreation() {
        val restore = StateRestorationTester(compose)
        compose.mainClock.autoAdvance = false
        restore.setContent {
            SfTheme(darkTheme = false, reducedMotion = false) {
                Surface(Modifier.testTag(TAG), color = MaterialTheme.colorScheme.background) {
                    SfPlayOnce(Unit) {
                        Column(Modifier.padding(80.dp, 110.dp).sfEnter()) { SfSuccessBurst() }
                    }
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeBy(3000)
        val end = compose.onNodeWithTag(TAG).captureToImage()
        restore.emulateSavedInstanceStateRestore()
        compose.mainClock.advanceTimeByFrame()
        assertTrue("no replay: the end state at once", end.same(compose.onNodeWithTag(TAG).captureToImage()))
    }

    @Test fun play_once_plays_the_first_time() {
        show { SfPlayOnce(Unit) { Box(Modifier.padding(80.dp, 110.dp)) { SfSuccessBurst() } } }
        assertFalse(at(150).same(at(2000)))
    }

    /** TabletAccess: the step before draws its check first, then this one is outlined as the active step. */
    @Test fun step_turns_active_once_the_check_has_drawn() {
        var state by mutableStateOf(SfStepState.Waiting)
        // As TabletAccess calls it: inside SfPlayOnce(state), which turns played one frame after the change.
        show { Box(Modifier.width(400.dp)) { SfPlayOnce(state) { SfStepRow(2, "Display over other apps", "Lets the phone start a show here", state, "Allowed") } } }
        val waiting = at(0)
        change { state = SfStepState.Active }
        assertTrue("still waiting while the check draws", waiting.same(at(400)))
        assertFalse("active after the check", waiting.same(at(200, "step_active_600ms")))
    }

    @Test fun step_turns_active_at_once_under_reduced_motion() {
        var state by mutableStateOf(SfStepState.Waiting)
        show(reduced = true) { Box(Modifier.width(400.dp)) { SfStepRow(2, "Display over other apps", "Lets the phone start a show here", state, "Allowed") } }
        val waiting = at(0)
        change { state = SfStepState.Active }
        assertFalse(waiting.same(at(0)))
    }

    /** Devices board: only the supporting line crosses over; the headline stays put. */
    @Test fun list_item_supporting_line_crossfades() {
        var line by mutableStateOf<String?>("Online")
        show { Box(Modifier.width(320.dp)) { SfListItem("Ethan's tablet", supporting = line) } }
        change { line = "Playing Bluey" }
        val mid = at(32, "list_item_crossfade_48ms")
        assertFalse("still fading", mid.same(at(1_000)))
    }

    @Test fun list_item_supporting_line_swaps_at_once_under_reduced_motion() {
        var line by mutableStateOf<String?>("Online")
        show(reduced = true) { Box(Modifier.width(320.dp)) { SfListItem("Ethan's tablet", supporting = line) } }
        change { line = "Playing Bluey" }
        assertTrue("swapped by the next frame", at(16).same(at(1_000)))
    }

    /** Leftmost ink x within the last text line of the image (the error message under the field). */
    private fun inkLeftOfLastLine(img: ImageBitmap): Int {
        val m = img.toPixelMap()
        val bg = m[0, 0]
        val bottom = (img.height - 1 downTo 0).first { y -> (0 until img.width).any { m[it, y] != bg } }
        return (0 until img.width).first { x -> (bottom - 30..bottom).any { y -> m[x, y] != bg } }
    }

    private fun redTop(img: ImageBitmap): Int {
        val m = img.toPixelMap()
        for (y in 0 until img.height) for (x in 0 until img.width) if (m[x, y] == Color.Red) return y
        return -1
    }

    private fun redCount(img: ImageBitmap): Int {
        val m = img.toPixelMap()
        var n = 0
        for (y in 0 until img.height) for (x in 0 until img.width) if (m[x, y] == Color.Red) n++
        return n
    }

    private fun entering(kind: SfEnter) =
        show { Box(Modifier.size(200.dp)) { Box(Modifier.size(60.dp).sfEnter(kind = kind).background(Color.Red)) } }

    @Test fun sheet_rises_over_sheet_millis() {
        entering(SfEnter.Sheet)
        val top = 32 * 3 // SfSpacing.xl at xxhdpi; the red square rests here
        assertTrue("full height down at 0 ms", redTop(at(0)) in (top + 60 * 3 - 2)..(top + 60 * 3 + 2))
        val early = at(360)
        val end = at(40) // 400 ms
        assertFalse("not settled at 360 ms", early.same(end))
        assertTrue("at rest at 400 ms", redTop(end) == top && end.same(at(300)))
        assertTrue("opaque all the way", redCount(end) == 180 * 180)
    }

    @Test fun drop_falls_over_drop_millis() {
        val first = drop(0f)
        assertTrue("-36 dp and no alpha at 0 ms", first.offsetDp == -36f && first.alpha == 0f)
        val last = drop(1f)
        assertTrue("0 and 1 at 480 ms", last.offsetDp == 0f && last.alpha == 1f)
        entering(SfEnter.Drop)
        val mid = at(240)
        val end = at(240) // 480 ms
        assertFalse("still falling at 240 ms", mid.same(end))
        assertTrue("settled at 480 ms", end.same(at(300)) && redCount(end) == 180 * 180)
    }

    @Test fun bob_moves_no_faster_than_300ms() {
        val bob = TargetBasedAnimation(SfMotion.bob, Float.VectorConverter, 0f, 1f)
        val v = (0..3000 step 50).associateWith { bob.getValueFromNanos(it * 1_000_000L) }
        assertTrue("rest before 2100 ms", v.filterKeys { it <= 2100 }.values.all { it == 0f })
        val atOne = v.filterValues { it == 1f }.keys.min()
        val atDip = v.filterValues { it == -0.25f }.keys.min()
        assertTrue("rest to 1 spans 300 ms", atOne - v.filterKeys { it < atOne }.filterValues { it == 0f }.keys.max() >= 300)
        assertTrue("1 to -0.25 spans 300 ms", atDip - atOne >= 300)
        assertTrue("back to rest in 300 ms", 3000 - atDip >= 300 && v.getValue(3000) == 0f)
    }

    private var rise by mutableStateOf(1)

    private fun bumping(enabled: Boolean = true, reduced: Boolean = false) {
        rise = 1
        show(reduced) { Box(Modifier.size(100.dp)) { Box(Modifier.size(60.dp).sfBump(rise, enabled).background(Color.Red)) } }
    }

    @Test fun bump_peaks_at_half_pop() {
        bumping()
        val rest = redCount(at(0))
        change { rise = 2 } // advances one 16 ms frame
        at(176) // 192 ms in
        // The animation starts a frame after the change; the peak is within a couple of frames of 210 ms.
        val peak = (0..3).maxOf { redCount(at(16)) }
        assertTrue("1.3 at about 210 ms: $peak of $rest", peak.toFloat() / rest in 1.66f..1.72f)
        assertTrue("1 at 420 ms", redCount(at(210)) == rest)
    }


    private var badgeState by mutableStateOf<Int?>(3)

    private fun navWithBadge(start: Int, reduced: Boolean = false) {
        badgeState = start
        show(reduced) { Box(Modifier.width(360.dp)) { SfNavBar(listOf(SfNavItem("Shows", SfIcon.Shows), SfNavItem("Trip", SfIcon.Trip, badgeState)), 0, {}, rail = false) } }
    }

    @Test fun nav_badge_bumps_only_when_rising() {
        navWithBadge(3)
        assertTrue("no bump on first composition", at(16).same(at(600)))
        change { badgeState = 4 }
        val rising = at(210)
        assertFalse("3 to 4 bumps", rising.same(at(400)))
        change { badgeState = 2 }
        val falling = at(16)
        assertTrue("4 to 2 does not", falling.same(at(600)))
    }

    @Test fun no_bump_under_reduced_motion() {
        bumping(reduced = true)
        val rest = redCount(at(0))
        change { rise = 2 }
        assertTrue(redCount(at(210)) == rest)
    }

    @Test fun nav_badge_does_not_bump_under_reduced_motion() {
        navWithBadge(3, reduced = true)
        change { badgeState = 4 }
        assertTrue("jumps, no bump", at(16).same(at(210)))
    }

    private var routeProgress by mutableStateOf(0.3f)
    private var routeReady by mutableStateOf(false)

    private fun route(reduced: Boolean = false, ready: Boolean = false, progress: Float = 0.3f) {
        routeProgress = progress
        routeReady = ready
        show(reduced) { Box(Modifier.width(250.dp)) { SfRouteLine(routeProgress, routeReady) } }
    }

    private fun primaryCount(img: ImageBitmap): Int {
        val m = img.toPixelMap()
        var n = 0
        for (y in 0 until img.height) for (x in 0 until img.width) if (m[x, y] == Color(0xFF00696B)) n++
        return n
    }

    @Test fun route_line_morphs_over_morph_millis() {
        route()
        at(100)
        change { routeProgress = 0.7f } // 16 ms
        val mid = at(584) // 600 ms
        val end = at(116) // 716 ms
        assertFalse("not there at 600 ms", mid.same(end))
        assertTrue("there at 700 ms", end.same(at(1000)))
    }

    @Test fun route_line_jumps_under_reduced_motion() {
        route(reduced = true)
        val before = at(100)
        change { routeProgress = 0.7f }
        val after = at(16)
        assertFalse("changed", before.same(after))
        assertTrue("already there", after.same(at(1000)))
    }

    @Test fun pin_bumps_once_when_ready() {
        route(progress = 0.3f)
        at(100)
        change { routeReady = true }
        at(584) // 700 ms in: the line is about to arrive
        val series = (0..80).map { inkRight(at(16)) }
        val settled = series.last()
        // The pin (outer radius 8.5 dp) grows to 1.3 once, then is back; 3 px a dp.
        assertTrue("pin grew: ${series.max()} vs $settled", series.max() - settled >= 6)
        assertTrue("once: back to rest and stays", series.takeLast(20).all { it == settled })
    }

    private var arrowDone by mutableStateOf(false)

    private fun arrow(reduced: Boolean = false, done: Boolean = false, offScreen: Boolean = false) {
        arrowDone = done
        show(reduced) {
            Box(Modifier.size(100.dp)) { SfDownloadArrow(arrowDone, if (offScreen) Modifier.offset(x = 5000.dp) else Modifier) }
        }
    }

    @Test fun arrow_bobs_only_while_waiting() {
        arrow()
        val rest = at(0)
        at(2300)
        assertFalse("moves while waiting", rest.same(at(100)))
    }

    @Test fun arrow_still_when_done() {
        arrow(done = true)
        at(1000)
        assertTrue(at(0).same(at(3000)))
    }

    @Test fun arrow_still_under_reduced_motion() {
        arrow(reduced = true)
        val rest = at(0)
        assertTrue("still under reduced motion", rest.same(at(3000)))
    }

    @Test fun arrow_still_off_screen() {
        arrow(offScreen = true)
        val off = at(0)
        assertTrue("still off screen", off.same(at(3000)))
    }

    @Test fun arrow_done_morph_over_morph_millis() {
        arrow()
        at(100)
        change { arrowDone = true }
        val mid = at(334) // 350 ms
        val end = at(366) // 716 ms
        assertFalse("not done at 350 ms", mid.same(end))
        assertTrue("done at 700 ms", end.same(at(1000)))
    }

    private var badgeKind by mutableStateOf(SfBadgeKind.CanPlay)

    private fun badge(start: SfBadgeKind, reduced: Boolean = false) {
        badgeKind = start
        show(reduced) { Box(Modifier.size(60.dp), contentAlignment = androidx.compose.ui.Alignment.Center) { SfTabletBadge("E", badgeKind, "Ethan") } }
    }

    private fun inkRight(img: ImageBitmap): Int {
        val m = img.toPixelMap()
        val bg = m[0, 0]
        for (x in img.width - 1 downTo 0) for (y in 0 until img.height) if (m[x, y] != bg) return x
        return -1
    }

    private fun inkWidth(img: ImageBitmap): Int {
        val m = img.toPixelMap()
        val bg = m[0, 0]
        var lo = img.width
        var hi = -1
        for (y in 0 until img.height) for (x in 0 until img.width) if (m[x, y] != bg) { lo = minOf(lo, x); hi = maxOf(hi, x) }
        return hi - lo + 1
    }

    @Test fun badge_fills_and_bumps_on_downloaded() {
        badge(SfBadgeKind.CanPlay)
        val rest = inkWidth(at(100))
        change { badgeKind = SfBadgeKind.Downloaded }
        at(160)
        val peak = (0..3).maxOf { inkWidth(at(16)) }
        assertTrue("1.3 at about 210 ms: $peak of $rest", peak.toFloat() / rest in 1.25f..1.33f)
        val end = at(250) // 420 ms: filled
        assertTrue("1 at 420 ms", inkWidth(end) == rest)
        assertTrue("filled", end.same(at(1000)))
    }

    @Test fun badge_still_on_first_composition() {
        badge(SfBadgeKind.Downloaded)
        assertTrue(at(16).same(at(1000)))
    }

    // J28: a tab switch fades through, the new tab growing from 98 %.
    private var tabB by mutableStateOf(false)

    private fun fadeThrough(reduced: Boolean = false) {
        tabB = false
        show(reduced) {
            val r = sfReducedMotion()
            AnimatedContent(tabB, transitionSpec = { sfFadeThrough(r) }) { b ->
                Box(Modifier.size(100.dp)) { if (b) Box(Modifier.fillMaxSize().testTag("b").background(Color.Red)) }
            }
        }
    }

    private fun bBounds() = compose.onNodeWithTag("b").fetchSemanticsNode().boundsInRoot

    /** The red channel at the new tab's centre: 0 shows the background through it, 1 is opaque red. */
    private fun bRed(): Float {
        val img = compose.onNodeWithTag(TAG).captureToImage()
        val c = bBounds().center
        val top = compose.onNodeWithTag(TAG).fetchSemanticsNode().boundsInRoot.topLeft
        val bg = Color(0xFFF4F7F6)
        val px = img.toPixelMap()[(c.x - top.x).toInt(), (c.y - top.y).toInt()]
        return (px.green - bg.green) / (Color.Red.green - bg.green)
    }

    @Test fun fade_through_scales_from_98() {
        fadeThrough()
        val full = with(compose.density) { 100.dp.toPx() }
        change { tabB = true }
        val start = bBounds()
        assertEquals("98 % at 0 ms", 0.98f, start.width / full, 0.003f)
        assertEquals("transparent at 0 ms", 0f, bRed(), 0.02f)
        at(150)
        assertTrue("fading in at 150 ms", bRed() in 0.05f..0.98f)
        at(170) // 320 ms
        val end = bBounds()
        assertEquals("full size at 300 ms", 1f, end.width / full, 0.001f)
        assertEquals("opaque at 300 ms", 1f, bRed(), 0.01f)
        assertEquals("no translation", start.center.x, end.center.x, 0.5f)
        assertEquals("no translation", start.center.y, end.center.y, 0.5f)
    }

    @Test fun fade_through_none_reduced() {
        fadeThrough(reduced = true)
        val full = with(compose.density) { 100.dp.toPx() }
        change { tabB = true }
        assertEquals(1f, bBounds().width / full, 0.001f)
        assertEquals(1f, bRed(), 0.01f)
    }

    // J29: a deleted tile shrinks to 85 % and fades, then the caller drops it.
    private var exiting by mutableStateOf(false)
    private var gone = 0

    private fun exit(reduced: Boolean = false) {
        exiting = false
        gone = 0
        show(reduced) { Box(Modifier.size(100.dp).sfExit(exiting) { gone++ }) { Box(Modifier.fillMaxSize().testTag("x").background(Color.Red)) } }
    }

    private fun xScale() = compose.onNodeWithTag("x").fetchSemanticsNode().boundsInRoot.width / with(compose.density) { 100.dp.toPx() }

    @Test fun exit_shrinks_to_85_over_exit_millis() {
        exit()
        assertEquals(1f, xScale(), 0.001f)
        change { exiting = true }
        at(130)
        assertTrue("shrinking at 130 ms: ${xScale()}", xScale() in 0.851f..0.999f)
        at(100) // 246 ms
        assertEquals("not gone before 260 ms", 0, gone)
        at(50) // 296 ms
        assertEquals("gone once at 260 ms", 1, gone)
        assertEquals(0.85f, xScale(), 0.001f)
        at(1000)
        assertEquals("only once", 1, gone)
    }

    @Test fun exit_immediate_reduced() {
        exit(reduced = true)
        change { exiting = true }
        assertEquals(1, gone)
        at(1000)
        assertEquals(1, gone)
    }

    // J29: the Undo snackbar.
    private var timeouts = 0

    private fun snack(hold: Long?) {
        timeouts = 0
        show {
            Box(Modifier.size(360.dp, 200.dp)) {
                SfSnackbar("Moon Bakery deleted", "Undo", {}, { timeouts++ }, hold, Modifier.align(androidx.compose.ui.Alignment.BottomCenter))
            }
        }
    }

    private fun snackTop() = compose.onNodeWithText("Moon Bakery deleted").fetchSemanticsNode().boundsInRoot.top

    @Test fun snackbar_rises_over_state_change() {
        snack(null)
        val first = snackTop()
        at(150)
        val mid = snackTop()
        at(170) // 320 ms
        val rest = snackTop()
        val rise = with(compose.density) { 24.dp.toPx() }
        assertEquals("24 dp down at 0 ms", rise, first - rest, 1f)
        assertTrue("rising at 150 ms", mid > rest && mid < first)
        at(1000)
        assertEquals("at rest from 300 ms", rest, snackTop())
    }

    @Test fun snackbar_times_out_after_hold() {
        snack(SfMotion.UNDO_MILLIS.toLong())
        at(3900)
        assertEquals(0, timeouts)
        at(200)
        assertEquals(1, timeouts)
        at(5000)
        assertEquals(1, timeouts)
    }

    @Test fun snackbar_stays_with_null_hold() {
        snack(null)
        at(60_000)
        assertEquals(0, timeouts)
    }

    // J30: the Trip tab's progress ring.
    private var ring by mutableStateOf<Float?>(null)

    private fun navRing(start: Float?) {
        ring = start
        show {
            Box(Modifier.width(360.dp)) {
                SfNavBar(listOf(SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Shows", SfIcon.Shows), SfNavItem("Trip", SfIcon.Trip, progress = ring)), 0, {}, rail = false)
            }
        }
    }

    private fun colorCount(img: ImageBitmap, color: Color): Int {
        val m = img.toPixelMap()
        var n = 0
        for (y in 0 until img.height) for (x in 0 until img.width) if (m[x, y] == color) n++
        return n
    }

    @Test fun ring_animates_and_bumps_at_full() {
        navRing(0.33f)
        val third = primaryCount(at(600))
        change { ring = 0.67f }
        val mid = primaryCount(at(234)) // 250 ms
        val twoThirds = at(286) // 520 ms
        assertTrue("filling at 250 ms: $third < $mid < ${primaryCount(twoThirds)}", mid > third && mid < primaryCount(twoThirds))
        assertTrue("settled by 500 ms", twoThirds.same(at(500)))
        // The Trip icon is the unselected tint; it bumps once when the ring is full.
        val tint = Color(0xFF4A5A59)
        val rest = colorCount(at(0), tint)
        change { ring = 1f }
        val series = (0..50).map { colorCount(at(16), tint) }
        // The labels share the tint and stay; the icon alone grows by over half its area at 1.3.
        assertTrue("bumped: ${series.max()} vs $rest", series.max() - rest > 150)
        assertTrue("once, then still", series.takeLast(15).all { it == series.last() } && series.last() == rest)
    }

    // J28: on the rail the selected pill glides between items.
    private var railSelected by mutableStateOf(0)

    /** Top and height of the selected pill: the run of exact primaryContainer pixels. */
    private fun pill(img: ImageBitmap): Pair<Int, Int> {
        val m = img.toPixelMap()
        val pc = Color(0xFFD2EFEE)
        val ys = (0 until img.height).filter { y -> (0 until img.width).any { m[it, y] == pc } }
        return ys.first() to ys.last() - ys.first()
    }

    @Test fun rail_pill_glides() {
        railSelected = 0
        show {
            Box(Modifier.height(400.dp)) {
                SfNavBar(listOf(SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Shows", SfIcon.Shows), SfNavItem("Trip", SfIcon.Trip)), railSelected, {}, rail = true)
            }
        }
        val (top0, height) = pill(at(16))
        change { railSelected = 2 }
        val (midTop, midHeight) = pill(at(134)) // 150 ms
        val (top2, endHeight) = pill(at(400))
        assertTrue("between the items at 150 ms: $top0 < $midTop < $top2", midTop in (top0 + 1) until top2)
        // Between pixels the edge rows blend, so a gliding pill may lose a row.
        assertTrue("one whole pill, not a crossfade: $height $midHeight $endHeight", midHeight in height - 1..height && endHeight == height)
    }

    // J31: the tablet's first link.
    private var linked by mutableStateOf(false)

    private fun linkBadge(start: Boolean, drawIn: Boolean = false, reduced: Boolean = false) {
        linked = start
        show(reduced) { SfLinkBadge(linked, drawIn = drawIn) }
    }

    @Test fun link_badge_draws_once() {
        // The board's timeline.
        with(linkFrame(0f)) { assertTrue(first == 0f && second == 0f && tint == 0f) }
        with(linkFrame(700f)) { assertTrue(first == 1f && second < 1f && tint == 0f) }
        with(linkFrame(820f)) { assertTrue(second == 1f && tint > 0f && tint < 1f) }
        with(linkFrame(1200f)) { assertTrue(tint == 1f) }
        linkBadge(false)
        at(500)
        change { linked = true }
        val start = at(0)
        assertEquals("nothing drawn at 0 ms", 0, primaryCount(start))
        val mid = at(600)
        val end = at(616) // 1216 ms
        assertFalse("still drawing at 600 ms", mid.same(end))
        assertTrue("still for 3 s after 1200 ms", end.same(at(3000)))
    }

    @Test fun link_badge_draws_in_when_composed_with_draw_in() {
        linkBadge(true, drawIn = true)
        assertEquals("nothing drawn yet", 0, primaryCount(at(0)))
        val end = at(1216)
        assertTrue("drawn", primaryCount(end) > 0)
        assertTrue("still after", end.same(at(3000)))
    }

    @Test fun link_badge_breathes_only_waiting() {
        linkBadge(false)
        val rest = at(0)
        assertFalse("breathes while waiting", rest.same(at(1400)))
        change { linked = true }
        val done = at(1300)
        assertTrue("still once linked", done.same(at(2800)))
    }

    @Test fun link_badge_still_when_first_composed_linked() {
        linkBadge(true)
        val first = at(0)
        assertTrue("drawn at once", primaryCount(first) > 0)
        assertTrue("still", first.same(at(3000)))
    }

    @Test fun link_badge_drawn_at_once_reduced() {
        linkBadge(false, reduced = true)
        change { linked = true }
        val first = at(0)
        assertTrue("drawn at once", primaryCount(first) > 0)
        assertTrue("still", first.same(at(3000)))
    }

    private fun progressSpec(reduced: Boolean): AnimationSpec<Float> {
        var spec: AnimationSpec<Float>? = null
        compose.setContent { SfTheme(darkTheme = false, reducedMotion = reduced) { spec = sfProgressSpec(1_000) } }
        compose.waitForIdle()
        return spec!!
    }

    // Showtrip's Remote ring (final review m5): a linear fill between ticks, a jump under reduced motion.
    @Test fun progress_is_linear_or_a_jump_under_reduced_motion() {
        val spec = progressSpec(reduced = false)
        assertTrue(spec is TweenSpec<Float> && spec.durationMillis == 1_000 && spec.easing == com.senalflow.ui.tokens.SfMotion.progressEasing)
    }

    @Test fun progress_jumps_under_reduced_motion() {
        assertTrue(progressSpec(reduced = true) is SnapSpec<Float>)
    }

    private fun sample(spec: androidx.compose.animation.core.InfiniteRepeatableSpec<Float>, ms: Long) =
        TargetBasedAnimation(spec, Float.VectorConverter, 0f, 1f).getValueFromNanos(ms * 1_000_000)

    @Test
    fun blink_closes_at_4032_only() {
        for (ms in listOf(0L, 3000, 3906, 4200, 4200 + 3000)) assertEquals("ms $ms", 0f, sample(SfMotion.blink, ms), 1e-4f)
        assertEquals(1f, sample(SfMotion.blink, 4032), 1e-4f)
    }

    @Test
    fun blink_and_twitch_segments_are_eased() {
        for ((spec, ms) in listOf(SfMotion.blink to 3969L, SfMotion.twitch to 5040L)) {
            val v = sample(spec, ms)
            assertTrue("ms $ms value $v", v > 0f && v < 1f && kotlin.math.abs(v - 0.5f) > 0.01f)
        }
    }

    @Test
    fun twitch_peaks_at_5152_and_recoils() {
        assertEquals(1f, sample(SfMotion.twitch, 5152), 1e-4f)
        assertEquals(-1f / 3f, sample(SfMotion.twitch, 5376), 1e-4f)
        for (ms in listOf(4928L, 5600)) assertEquals("ms $ms", 0f, sample(SfMotion.twitch, ms), 1e-4f)
    }

    private var syncDots by mutableStateOf(listOf<SfSyncDot>())
    private var syncPulse by mutableStateOf(0)

    private fun together(vararg at: Float) = at.mapIndexed { i, p -> SfSyncDot("$i", "ABC"[i].toString(), p, SfSyncDotState.Together) }

    private fun sync(dots: List<SfSyncDot>, reduced: Boolean = false) {
        syncDots = dots
        syncPulse = 0
        show(reduced) { Box(Modifier.width(300.dp)) { SfSyncLine(syncDots, listOf("Start", "End"), syncPulse, "state") } }
    }

    /** Mean row of the pixels of exactly [color], or NaN if none. */
    private fun meanRow(img: ImageBitmap, color: Color): Float {
        val m = img.toPixelMap()
        var sum = 0L
        var n = 0
        for (y in 0 until img.height) for (x in 0 until img.width) if (m[x, y] == color) { sum += y; n++ }
        return if (n == 0) Float.NaN else sum.toFloat() / n
    }

    /** Exact primary pixels in each third of the width: one dot each when the dots sit at 0.1, 0.5 and 0.9. */
    private fun primaryThirds(img: ImageBitmap): List<Int> {
        val m = img.toPixelMap()
        val counts = IntArray(3)
        for (y in 0 until img.height) for (x in 0 until img.width) if (m[x, y] == Color(0xFF00696B)) counts[x * 3 / img.width]++
        return counts.toList()
    }

    @Test fun sync_dots_slide_over_morph_millis() {
        sync(together(0.18f, 0.86f))
        at(600)
        change { syncDots = together(0.54f, 0.86f) } // 16 ms
        val mid = at(584) // 600 ms
        val end = at(116) // 716 ms
        assertFalse("not there at 600 ms", mid.same(end))
        assertTrue("there at 700 ms", end.same(at(1000)))
    }

    @Test fun sync_dot_drops_off_line() {
        sync(together(0.2f, 0.5f, 0.8f))
        at(600)
        change { syncDots = together(0.2f, 0.5f) + SfSyncDot("2", "C", 0.8f, SfSyncDotState.Dropped) }
        val dropped = at(500, "sync_dropped_500ms")
        val amber = meanRow(dropped, Color(0xFFFFF1DC))
        val line = meanRow(dropped, Color(0xFF00696B))
        // 20 dp at 3 px a dp.
        assertTrue("amber fill 20 dp below the line: $amber vs $line", (amber - line - 60f).let { it > -3f && it < 3f })
        assertTrue("settled", dropped.same(at(1000)))
    }

    @Test fun unison_bump_once() {
        sync(together(0.1f, 0.5f, 0.9f))
        val rest = primaryThirds(at(600))
        change { syncPulse = 1 } // 16 ms
        at(160) // 176 ms
        val frames = (0..4).map { primaryThirds(at(16)) }
        val peak = frames.indices.maxBy { frames[it][0] }
        for (dot in 0..2) {
            assertEquals("dot $dot peaks in the same frame", peak, frames.indices.maxBy { frames[it][dot] })
            val ratio = frames[peak][dot].toFloat() / rest[dot]
            assertTrue("dot $dot at about 1.3: $ratio", ratio in 1.55f..1.8f)
        }
        val end = at(420)
        assertEquals("1 at 420 ms", rest, primaryThirds(end))
        assertTrue("still for 3 s", end.same(at(3000)))
    }

    @Test fun waiting_dots_breathe_only_while_waiting() {
        sync(listOf(SfSyncDot("a", "A", 0.2f, SfSyncDotState.Waiting), SfSyncDot("b", "B", 0.6f, SfSyncDotState.Waiting)))
        assertFalse("breathing", at(16).same(at(1400)))
        change { syncDots = together(0.2f, 0.6f) }
        at(600)
        assertTrue("still once together", at(16).same(at(1400)))
    }

    @Test fun no_motion_reduced() {
        sync(listOf(SfSyncDot("0", "A", 0.18f, SfSyncDotState.Waiting), SfSyncDot("1", "B", 0.86f, SfSyncDotState.Waiting)), reduced = true)
        assertTrue("no breathe", at(16).same(at(1400)))
        change { syncDots = together(0.54f, 0.86f) }
        val moved = at(16)
        assertTrue("jumped, no slide", moved.same(at(1000)))
        change { syncPulse = 1 }
        assertTrue("no bump", moved.same(at(210)))
        change { syncDots = together(0.54f) + SfSyncDot("1", "B", 0.86f, SfSyncDotState.Dropped) }
        val dropped = at(16)
        assertTrue("dropped at once", dropped.same(at(1000)))
    }

    private var count by mutableStateOf<Int?>(3)

    @Test fun count_pops_on_change() {
        count = 3
        show { SfPlayButton(playing = false, onClick = {}, contentDescription = "Pause all", count = count, still = true) }
        val three = at(600)
        change { count = 2 }
        val mid = at(200)
        val two = at(400)
        assertFalse("2 is not 3", three.same(two))
        assertFalse("popping at 200 ms", mid.same(two))
        assertTrue("settled", two.same(at(1000)))
    }

    @Test fun still_play_button_has_no_halo() {
        show { SfPlayButton(playing = true, onClick = {}, contentDescription = "Pause all", still = true) }
        // A quarter halo cycle apart, so a running halo shows as a change between any two of these.
        val frames = listOf(at(600), at(600), at(600), at(600))
        assertTrue("no halo", frames.all { it.same(frames[0]) })
    }

    private fun needsTap(reduced: Boolean) =
        sync(together(0.5f, 0.8f) + SfSyncDot("2", "C", 0.02f, SfSyncDotState.NeedsTap), reduced)

    @Test fun needs_tap_halo_loops() {
        needsTap(reduced = false)
        val a = at(600)
        val b = at(600, "sync_needs_tap_halo_1200ms")
        assertFalse("halo moving", a.same(b))
    }

    @Test fun needs_tap_halo_stops_reduced() {
        needsTap(reduced = true)
        val a = at(600)
        assertTrue("no halo", a.same(at(600)) && a.same(at(1200)))
    }

    // B23: the Pro star tile.
    private var proState by mutableStateOf(SfProStarState.Idle)

    private fun proStar(start: SfProStarState, reduced: Boolean = false) {
        proState = start
        show(reduced) { SfProStar(proState, "Pro") }
    }

    /** The owned star's white fill, in pixels. */
    private fun whiteCount(img: ImageBitmap): Int {
        val m = img.toPixelMap()
        var n = 0
        for (x in 0 until img.width) for (y in 0 until img.height) if (m[x, y] == Color.White) n++
        return n
    }

    @Test fun pro_star_still_when_idle() {
        proStar(SfProStarState.Idle)
        val first = at(0)
        assertTrue("still over 2400 ms", listOf(600L, 600L, 600L, 600L).all { at(it).same(first) })
    }

    @Test fun pro_star_breathes_while_waiting() {
        proStar(SfProStarState.Waiting)
        val rest = at(0)
        assertFalse("breathing", rest.same(at(1400, "pro_star_waiting_1400ms")))
        change { proState = SfProStarState.Problem }
        val problem = at(16)
        assertTrue("still once it failed", problem.same(at(1400)))
    }

    @Test fun pro_star_owned_bumps_once() {
        proStar(SfProStarState.Waiting)
        change { proState = SfProStarState.Owned } // one 16 ms frame
        at(176) // 192 ms in
        val peakFrame = (0..3).map { at(16) }
        val settled = at(3000) // the ring is long gone
        val rest = whiteCount(settled)
        val peak = peakFrame.maxOf { whiteCount(it) }
        // Area grows by 1.3 squared, less the anti-aliased edge.
        assertTrue("1.3 at about 210 ms: $peak of $rest", peak.toFloat() / rest in 1.5f..1.75f)
        assertTrue("still for 3 s", settled.same(at(1000)) && settled.same(at(2000)))
    }

    @Test fun pro_star_owned_settles_at_420_ms() {
        proStar(SfProStarState.Waiting)
        change { proState = SfProStarState.Owned }
        // The bump starts a frame after the change, so this is 420 ms into it.
        val at420 = at(420, "pro_star_owned_420ms")
        val settled = whiteCount(at(3000))
        val now = whiteCount(at420)
        // Within a pixel or two: the last frame's easing tail.
        assertTrue("scale 1 at 420 ms: $now of $settled", kotlin.math.abs(now - settled) <= settled / 200)
    }

    @Test fun pro_star_still_when_first_composed_owned() {
        proStar(SfProStarState.Owned)
        val first = at(0)
        assertTrue(first.same(at(1200)) && first.same(at(3000)))
    }

    @Test fun pro_star_no_motion_reduced() {
        proStar(SfProStarState.Waiting, reduced = true)
        val waiting = at(0)
        assertTrue("no breathe", waiting.same(at(1400)))
        change { proState = SfProStarState.Owned }
        val owned = at(0)
        assertFalse("owned shows at once", owned.same(waiting))
        assertTrue("no bump, no ring", owned.same(at(210)) && owned.same(at(3000)))
    }
}

private const val TAG = "motion"

internal fun ImageBitmap.same(other: ImageBitmap): Boolean {
    if (width != other.width || height != other.height) return false
    val a = toPixelMap()
    val b = other.toPixelMap()
    for (x in 0 until width) for (y in 0 until height) if (a[x, y] != b[x, y]) return false
    return true
}
