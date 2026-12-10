package com.senalflow.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes
import kotlin.math.roundToInt

/**
 * Where a tablet stands in a shared start: [Waiting] to open (grey, breathing), [Ready] and [Together] lined up (teal),
 * [NeedsTap] waiting for a tap on the tablet (amber, at the line's left end, with a halo), [Dropped] out (amber, below
 * the line).
 */
public enum class SfSyncDotState { Waiting, Ready, Together, NeedsTap, Dropped }

/** One tablet on an [SfSyncLine]: [letter] in its dot, at [position] from 0 (start) to 1 (end) along the line. */
public data class SfSyncDot(val key: String, val letter: String, val position: Float, val state: SfSyncDotState)

/**
 * The Together board's central object: a card with a track and one lettered dot per tablet, and [labels] spaced apart
 * under it. Dots slide to a new position over [SfMotion.MORPH_MILLIS] and change colour over
 * [SfMotion.STATE_CHANGE_LONG_MILLIS]; a dropped dot also moves down off the line. While any dot is waiting, the
 * waiting dots breathe; otherwise a dot that needs a tap has a halo. That is the one loop. Each change of [pulse] after
 * the first composition bumps every [SfSyncDotState.Together] dot at the same moment. Reduced motion: no slide, breathe,
 * halo or bump. Screen readers hear [stateDescription] on the card and the labels; the dots and track are cleared.
 */
@Composable
public fun SfSyncLine(dots: List<SfSyncDot>, labels: List<String>, pulse: Int, stateDescription: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val gate = rememberLoopGate()
    val waiting = dots.any { it.state == SfSyncDotState.Waiting }
    val breathe = rememberLoop(SfMotion.breathe, rest = 0f, run = gate.running(waiting))
    // J21: one loop per screen, so the halo waits until nobody breathes.
    val halo = rememberLoop(SfMotion.halo(0), rest = 1f, run = gate.running(!waiting && dots.any { it.state == SfSyncDotState.NeedsTap }))
    Column(
        modifier.then(gate.modifier).fillMaxWidth()
            .background(colors.surface, RoundedCornerShape(SfSizes.syncCorner))
            .padding(start = SfSizes.syncPadSide, top = SfSizes.syncPadTop, end = SfSizes.syncPadSide, bottom = SfSizes.syncPadBottom)
            .semantics { this.stateDescription = stateDescription },
    ) {
        // Room under the line for a dropped dot.
        BoxWithConstraints(Modifier.fillMaxWidth().height(SfSizes.syncDot + SfSizes.syncDrop)) {
            Box(
                Modifier.padding(top = (SfSizes.syncDot - SfSizes.syncTrack) / 2).fillMaxWidth().height(SfSizes.syncTrack)
                    .background(colors.surfaceContainerHigh, CircleShape),
            )
            val travel = maxWidth - SfSizes.syncDot
            dots.forEach { dot -> key(dot.key) { SyncDot(dot, travel, pulse, breathe, halo) } }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
private fun SyncDot(dot: SfSyncDot, travel: Dp, pulse: Int, breathe: State<Float>, halo: State<Float>) {
    val colors = MaterialTheme.colorScheme
    val warning = LocalSfWarning.current
    val reduced = LocalSfReducedMotion.current
    fun <T> spec(millis: Int): AnimationSpec<T> = if (reduced) snap() else tween(millis, easing = SfMotion.easing)
    val state = dot.state
    val amber = state == SfSyncDotState.Dropped || state == SfSyncDotState.NeedsTap
    val x by animateFloatAsState(if (state == SfSyncDotState.NeedsTap) NEEDS_TAP_AT else dot.position.coerceIn(0f, 1f), spec(SfMotion.MORPH_MILLIS))
    val down by animateFloatAsState(if (state == SfSyncDotState.Dropped) 1f else 0f, spec(SfMotion.STATE_CHANGE_LONG_MILLIS))
    val fill by animateColorAsState(
        when (state) {
            SfSyncDotState.Waiting -> colors.onSurfaceVariant
            SfSyncDotState.Ready, SfSyncDotState.Together -> colors.primary
            else -> warning.container
        },
        spec(SfMotion.STATE_CHANGE_LONG_MILLIS),
    )
    val ink by animateColorAsState(if (amber) warning.onContainer else colors.onPrimary, spec(SfMotion.STATE_CHANGE_LONG_MILLIS))
    val edge by animateFloatAsState(if (amber) 1f else 0f, spec(SfMotion.STATE_CHANGE_LONG_MILLIS))
    Box(
        Modifier
            .offset { IntOffset((travel.toPx() * x).roundToInt(), (SfSizes.syncDrop.toPx() * down).roundToInt()) }
            .sfBump(pulse, enabled = state == SfSyncDotState.Together)
            .size(SfSizes.syncDot)
            .clearAndSetSemantics {}
            .graphicsLayer {
                if (state == SfSyncDotState.Waiting) {
                    val s = lerp(1f, BREATHE_SCALE, breathe.value)
                    scaleX = s
                    scaleY = s
                }
            }
            .drawBehind {
                val r = size.minDimension / 2
                val ring = SfSizes.syncDotRing.toPx()
                val border = SfSizes.border.toPx()
                // st-halo, as the play button's: a 2 dp ring growing to 1.4 while fading 0.6 to 0.
                val h = halo.value
                if (state == SfSyncDotState.NeedsTap && h < 1f) {
                    drawCircle(warning.onContainer, radius = r * lerp(1f, 1.4f, h), alpha = lerp(0.6f, 0f, h), style = Stroke(border))
                }
                drawCircle(fill, r)
                drawCircle(colors.surface, r - ring / 2, style = Stroke(ring))
                if (edge > 0f) drawCircle(warning.onContainer, r - ring - border / 2, alpha = edge, style = Stroke(border))
            },
        contentAlignment = Alignment.Center,
    ) {
        // Letter in dp whatever the font scale, so it always fits the dot (as SfTabletBadge).
        val base = MaterialTheme.typography.labelSmall
        val letterSize = with(LocalDensity.current) { SfSizes.syncDotLetter.toSp() }
        Text(dot.letter, color = ink, style = base.copy(fontSize = letterSize, lineHeight = letterSize, fontWeight = FontWeight.ExtraBold))
    }
}

// The Together board: a dot waiting for a tap sits at 2 % of the line.
private const val NEEDS_TAP_AT = 0.02f
private const val BREATHE_SCALE = 1.05f
