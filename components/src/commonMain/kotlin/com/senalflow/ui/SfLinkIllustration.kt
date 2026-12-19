package com.senalflow.ui

import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import com.senalflow.ui.tokens.SfMotion
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfSizes

/** Most tablets drawn; callers show the rest as a "+N" badge and put offline tablets among the drawn ones. */
public const val SF_LINK_MAX_TABLETS: Int = 3

/**
 * The shared link motif (LinkStates board): the phone on the left, a dotted line to each tablet on the right.
 * [linked] has one entry per drawn tablet, true when it is linked; coral dots sit only on linked lines.
 * [compact] draws it 64 dp tall and at most 210 dp wide for short windows, shrinking the drawing when several tablets need it.
 * An empty list draws one outline tablet with a plus. Decorative: the text beside it says the state.
 * The dots travel phone to tablet ([SfMotion.linkDot]) while on screen; under reduced motion they sit still on the line.
 * [linkingIn] are the drawn tablets that just linked: their line draws from the phone, the tablet pops in, then the
 * dots start. With [moving] false the dots rest at their quarter positions. It plays when an index joins the set, so pass it from a real state change, not on every screen visit.
 * [snapped] are linked tablets whose line snapped shut (a pairing just succeeded): the line turns solid over
 * [SfMotion.MORPH_MILLIS], then a check bumps in once (1.3 to 1 over [SfMotion.POP_MILLIS]); no dots travel on it. Reduced
 * motion shows the end state.
 */
@Composable
public fun SfLinkIllustration(linked: List<Boolean>, modifier: Modifier = Modifier, linkingIn: Set<Int> = emptySet(), moving: Boolean = true, compact: Boolean = false, snapped: Set<Int> = emptySet()) {
    val tablets = linked.take(SF_LINK_MAX_TABLETS)
    val colors = MaterialTheme.colorScheme
    val height = if (compact) SfSizes.linkIllustrationCompact else if (tablets.size > 2) SfSizes.linkIllustrationTall else SfSizes.linkIllustration
    val gate = rememberLoopGate()
    val run = steady(gate.running(moving && tablets.indices.any { tablets[it] && it !in snapped }))
    // One loop per dot, shared by every linked line; at rest the dots sit at a quarter, half and three quarters.
    val dots = List(DOTS) { rememberLoop(SfMotion.linkDot(it), rest = (it + 1f) / (DOTS + 1), run = run) }
    val line = rememberOnce(linkingIn, tween(SfMotion.STATE_CHANGE_LONG_MILLIS, easing = SfMotion.easing))
    val popIn = rememberOnce(linkingIn, tween(SfMotion.POP_MILLIS, easing = LinearEasing), delayMillis = SfMotion.STATE_CHANGE_MILLIS)
    val morph = rememberOnce(snapped, tween(SfMotion.MORPH_MILLIS, easing = SfMotion.easing))
    val bump = rememberOnce(snapped, tween(SfMotion.POP_MILLIS, easing = SfMotion.easing), delayMillis = SfMotion.MORPH_MILLIS)
    val width = if (compact) Modifier.widthIn(max = SfSizes.linkIllustrationCompactMaxWidth) else Modifier
    Canvas(modifier.then(gate.modifier).then(width).fillMaxWidth().height(height).clearAndSetSemantics {}) {
        // Board units are dp: the phone is 36x64 at x 4, each tablet 62x38 at the right edge, 42 apart.
        val count = maxOf(tablets.size, 1)
        // Compact shrinks the whole drawing when the tablets would not fit in its height.
        val u = if (compact) minOf(1.dp.toPx(), size.height / maxOf(64f, (count - 1) * 42f + 38f)) else 1.dp.toPx()
        val phoneTop = size.height / 2 - 32 * u
        val tabletLeft = size.width - 66 * u
        val firstTabletTop = (size.height - (count - 1) * 42 * u - 38 * u) / 2
        val lineStart = Offset(46 * u, size.height / 2)
        for (i in 0 until count) {
            val top = firstTabletTop + i * 42 * u
            val end = Offset(tabletLeft - 6 * u, top + 19 * u)
            val isLinked = tablets.getOrNull(i) == true
            val entering = isLinked && i in linkingIn
            val lineColor = if (isLinked || tablets.isEmpty()) colors.outline else colors.surfaceVariant
            val drawnTo = if (entering) lineStart + (end - lineStart) * line.value else end
            drawLine(lineColor, lineStart, drawnTo, 2 * u, StrokeCap.Round, PathEffect.dashPathEffect(floatArrayOf(3 * u, 6 * u)))
            val shut = isLinked && i in snapped
            if (shut) snapShut(lineStart, end, u, morph.value, bump.value, colors.primary, colors.onPrimary)
            if (isLinked && !shut && (!entering || popIn.value >= 1f)) {
                for (dot in dots) {
                    val p = dot.value
                    // st-link: fades in over the first 15 %, out over the last 15 %.
                    val alpha = minOf(1f, p / DOT_FADE, (1 - p) / DOT_FADE).coerceIn(0f, 1f)
                    drawCircle(colors.tertiary, 4.5f * u, lineStart + (end - lineStart) * p, alpha)
                }
            }
            if (tablets.isEmpty()) {
                drawRoundRect(
                    colors.outline, Offset(tabletLeft, top), Size(62 * u, 38 * u), CornerRadius(6 * u),
                    style = Stroke(2 * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4 * u, 4 * u))),
                )
                val c = Offset(tabletLeft + 31 * u, top + 19 * u)
                drawLine(colors.onSurfaceVariant, c - Offset(0f, 7 * u), c + Offset(0f, 7 * u), 2 * u, StrokeCap.Round)
                drawLine(colors.onSurfaceVariant, c - Offset(7 * u, 0f), c + Offset(7 * u, 0f), 2 * u, StrokeCap.Round)
            } else withTransform({
                if (entering) {
                    val pop = pop(popIn.value)
                    val pivot = Offset(tabletLeft + 31 * u, top + 19 * u)
                    rotate(pop.rotation, pivot)
                    scale(pop.scale, pop.scale, pivot)
                }
            }) {
                if (entering && popIn.value == 0f) return@withTransform
                device(
                    Offset(tabletLeft, top), Size(62 * u, 38 * u), 6 * u,
                    if (isLinked) colors.primary else colors.outline, colors.surfaceContainer,
                )
                val screen = if (isLinked) colors.primaryContainer else colors.surfaceContainerHigh
                drawRoundRect(screen, Offset(tabletLeft + 6 * u, top + 6 * u), Size(50 * u, 26 * u), CornerRadius(3 * u))
                if (isLinked) {
                    val p = Offset(tabletLeft + 27 * u, top + 13 * u)
                    drawPath(Path().apply { moveTo(p.x, p.y); lineTo(p.x + 9 * u, p.y + 6 * u); lineTo(p.x, p.y + 12 * u); close() }, colors.primary)
                }
            }
        }
        device(Offset(4 * u, phoneTop), Size(36 * u, 64 * u), 8 * u, colors.primary, colors.surfaceContainer)
        drawRoundRect(colors.outline, Offset(16 * u, phoneTop + 5 * u), Size(12 * u, 2.5f * u), CornerRadius(1.25f * u))
        drawRoundRect(colors.primaryContainer, Offset(11 * u, phoneTop + 20 * u), Size(22 * u, 22 * u), CornerRadius(3 * u))
    }
}

private const val DOTS = 3
private const val DOT_FADE = 0.15f

/** R2/R8: a solid line drawn to [progress], then a check on its middle that shrinks from 1.3 to 1 as [bump] goes to 1. */
private fun DrawScope.snapShut(start: Offset, end: Offset, u: Float, progress: Float, bump: Float, line: Color, mark: Color) {
    drawLine(line, start, start + (end - start) * progress, 4 * u, StrokeCap.Round)
    if (progress < 1f) return
    val c = start + (end - start) * 0.5f
    scale(1.3f - 0.3f * bump, c) {
        drawCircle(line, 15 * u, c)
        val check = Path().apply { moveTo(c.x - 7 * u, c.y + 0.5f * u); relativeLineTo(5 * u, 5 * u); relativeLineTo(9 * u, -10 * u) }
        drawPath(check, mark, style = Stroke(3 * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private fun DrawScope.device(topLeft: Offset, size: Size, radius: Float, stroke: Color, fill: Color) {
    drawRoundRect(fill, topLeft, size, CornerRadius(radius))
    drawRoundRect(stroke, topLeft, size, CornerRadius(radius), style = Stroke(2.5f.dp.toPx()))
}
