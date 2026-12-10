package com.senalflow.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion

/**
 * The tablet's first link with the phone (J31, "Tablet · First link" boards): a 168 dp tile with a link icon of two
 * halves. Waiting ([linked] false): grey halves held apart and the tile breathing ([SfMotion.breathe]) while on screen.
 * Linked: when [linked] turns true after the first composition, or when first composed linked with [drawIn], the
 * halves draw in primary (the second 120 ms after the first, [SfMotion.MORPH_MILLIS] each), the tile tints to
 * primaryContainer over [SfMotion.STATE_CHANGE_LONG_MILLIS] and the icon bumps once; nothing moves after 1200 ms.
 * Composed linked without [drawIn], or under reduced motion, it is drawn and tinted, still. TalkBack hears only its
 * state, "Looking for the phone" or "Linked"; say the result in text beside it.
 */
@Composable
public fun SfLinkBadge(linked: Boolean, modifier: Modifier = Modifier, drawIn: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val done = LocalSfReducedMotion.current || LocalSfPlayed.current
    val initial = remember { booleanArrayOf(true) }
    // Milliseconds into the link's timeline; a badge that does not play sits at the end.
    val time = remember(linked) { Animatable(if (linked && !done && (drawIn || !initial[0])) 0f else LINK_MILLIS.toFloat()) }
    SideEffect { initial[0] = false }
    LaunchedEffect(time) { if (time.value < LINK_MILLIS) time.animateTo(LINK_MILLIS.toFloat(), tween(LINK_MILLIS, easing = LinearEasing)) }
    val bumped by remember(time) { derivedStateOf { time.value >= BUMP_AT_MILLIS } }
    val gate = rememberLoopGate()
    val breathe = rememberLoop(SfMotion.breathe, rest = 0f, run = gate.running(!linked))
    Box(
        modifier
            .then(gate.modifier)
            .size(TILE)
            .clearAndSetSemantics { stateDescription = if (linked) "Linked" else "Looking for the phone" }
            .graphicsLayer {
                val s = lerp(1f, BREATHE_SCALE, breathe.value)
                scaleX = s
                scaleY = s
            }
            .drawBehind {
                val tint = if (linked) linkFrame(time.value).tint else 0f
                drawRoundRect(lerp(colors.surfaceContainerHigh, colors.primaryContainer, tint), cornerRadius = CornerRadius(TILE_CORNER.toPx()))
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(ICON).sfBump(linked && bumped, linked && bumped)) {
            val unit = size.minDimension / 24
            if (!linked) {
                // The board's waiting icon: the halves 1.6 apart each way, thinner and grey.
                halves(colors.onSurfaceVariant, unit, WAIT_STROKE, 1f, 1f, WAIT_APART)
            } else {
                val f = linkFrame(time.value)
                halves(colors.primary, unit, LINK_STROKE, f.first, f.second, 0f)
            }
        }
    }
}

/** The link timeline at [ms]: how much of each half is drawn and how far the tile has tinted, each eased. */
internal class LinkFrame(val first: Float, val second: Float, val tint: Float)

internal fun linkFrame(ms: Float): LinkFrame {
    fun part(start: Int, length: Int) = SfMotion.easing.transform(((ms - start) / length).coerceIn(0f, 1f))
    return LinkFrame(
        part(0, SfMotion.MORPH_MILLIS),
        part(SECOND_HALF_DELAY_MILLIS, SfMotion.MORPH_MILLIS),
        part(SfMotion.MORPH_MILLIS, SfMotion.STATE_CHANGE_LONG_MILLIS),
    )
}

private fun DrawScope.halves(color: Color, unit: Float, stroke: Float, first: Float, second: Float, apart: Float) {
    // Drawn in the board's 24-unit box, so the stroke is in units too.
    val style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
    scale(unit, unit, pivot = Offset.Zero) {
        translate(apart, -apart) { drawPart(FIRST_HALF, first, color, style) }
        translate(-apart, apart) { drawPart(SECOND_HALF, second, color, style) }
    }
}

private fun DrawScope.drawPart(path: Path, drawn: Float, color: Color, style: Stroke) {
    if (drawn <= 0f) return
    if (drawn >= 1f) return drawPath(path, color, style = style)
    val measure = PathMeasure().apply { setPath(path, false) }
    drawPath(Path().also { measure.getSegment(0f, measure.length * drawn, it, true) }, color, style = style)
}

// The board's two paths, in its 24-unit box.
private val FIRST_HALF = PathParser().parsePathString("M10 13a5 5 0 0 0 7.07 0l3-3a5 5 0 0 0-7.07-7.07l-1.5 1.5").toPath()
private val SECOND_HALF = PathParser().parsePathString("M14 11a5 5 0 0 0-7.07 0l-3 3a5 5 0 0 0 7.07 7.07l1.5-1.5").toPath()

private val TILE = 168.dp
private val TILE_CORNER = 40.dp
private val ICON = 96.dp

// Board strokes in the 24-unit box: 2 linked, 1.8 waiting.
private const val LINK_STROKE = 2f
private const val WAIT_STROKE = 1.8f
private const val WAIT_APART = 1.6f
private const val BREATHE_SCALE = 1.05f
private const val SECOND_HALF_DELAY_MILLIS = 120

// The bump (st-bump, POP_MILLIS) starts 760 ms in; the whole link is over at MORPH_MILLIS + STATE_CHANGE_LONG_MILLIS.
private const val BUMP_AT_MILLIS = 760f
private const val LINK_MILLIS = SfMotion.MORPH_MILLIS + SfMotion.STATE_CHANGE_LONG_MILLIS
