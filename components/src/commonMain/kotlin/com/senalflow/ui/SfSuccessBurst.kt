package com.senalflow.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes

/**
 * The success badge (AgentSetup board): a check in a round badge that pops in and draws itself, a ring going out and
 * confetti bursting, played once when first shown ([SfMotion.SUCCESS_MILLIS]). Under reduced motion only the finished
 * badge shows. The ring and confetti draw outside its bounds, so leave room around it. Decorative: say the success in text.
 */
@Composable
public fun SfSuccessBurst(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val time = rememberOnce(Unit, tween(SfMotion.SUCCESS_MILLIS, easing = LinearEasing))
    val bitColors = listOf(colors.tertiary, colors.primary, colors.inversePrimary)
    Canvas(modifier.size(SfSizes.successBadge)) {
        val u = 1.dp.toPx()
        val ms = time.value * SfMotion.SUCCESS_MILLIS
        val e = SfMotion.easing
        val c = center
        val r = size.minDimension / 2
        // st-ring: a 3 dp ring from the badge out to 2.8x, fading 0.55 to 0, in 900 ms.
        window(ms, 0, RING_MILLIS)?.let { f ->
            val p = e.transform(f)
            drawCircle(colors.primary, r * lerp(1f, 2.8f, p) - 1.5f * u, c, lerp(0.55f, 0f, p), Stroke(3 * u))
        }
        // st-burst: eight bits fly out turning, after 120 ms, for 1100 ms; in at 15 %, gone by the end.
        window(ms, BURST_DELAY_MILLIS, BURST_MILLIS)?.let { f ->
            val p = e.transform(f)
            val alpha = if (f < 0.15f) e.transform(f / 0.15f) else 1 - e.transform((f - 0.15f) / 0.85f)
            BITS.forEachIndexed { i, bit ->
                translate(bit[0] * u * p, bit[1] * u * p) {
                    rotate(bit[2] * p, c) {
                        scale(lerp(0.4f, 1f, p), c) {
                            drawRoundRect(bitColors[i % 3], Offset(c.x - 4 * u, c.y - 6 * u), Size(8 * u, 12 * u), CornerRadius(2 * u), alpha = alpha)
                        }
                    }
                }
            }
        }
        // st-pop on the badge, then st-draw on the check from 200 ms for 520 ms.
        val pop = pop(window(ms, 0, SfMotion.POP_MILLIS) ?: 1f)
        rotate(pop.rotation, c) {
            scale(pop.scale, c) {
                drawCircle(colors.primaryContainer, r, c, pop.alpha)
                val drawn = e.transform(window(ms, CHECK_DELAY_MILLIS, CHECK_MILLIS) ?: if (ms < CHECK_DELAY_MILLIS) 0f else 1f)
                if (drawn > 0f) drawCheck(colors.primary, drawn, Offset(c.x - 22 * u, c.y - 22 * u), 44 * u / 24, pop.alpha)
            }
        }
    }
}

/** Linear progress 0..1 of a window starting at [start] ms lasting [length] ms, or null outside it. */
private fun window(ms: Float, start: Int, length: Int): Float? =
    ((ms - start) / length).takeIf { it in 0f..1f }

private fun DrawScope.drawCheck(color: Color, drawn: Float, origin: Offset, unit: Float, alpha: Float) {
    // The board's check, M5 12 l5 5 9 -10 in a 24-unit box.
    val full = Path().apply {
        moveTo(origin.x + 5 * unit, origin.y + 12 * unit)
        lineTo(origin.x + 10 * unit, origin.y + 17 * unit)
        lineTo(origin.x + 19 * unit, origin.y + 7 * unit)
    }
    val measure = PathMeasure().apply { setPath(full, false) }
    val part = Path().also { measure.getSegment(0f, measure.length * drawn, it, true) }
    drawPath(part, color, alpha, Stroke(2.4f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

// The AgentSetup board's timeline in ms (SfMotion.SUCCESS_MILLIS is the whole of it).
private const val RING_MILLIS = 900
private const val BURST_DELAY_MILLIS = 120
private const val BURST_MILLIS = 1100
private const val CHECK_DELAY_MILLIS = 200
private const val CHECK_MILLIS = 520

// The board's confetti: end offset x, y in dp and turn in degrees.
private val BITS = listOf(
    floatArrayOf(-96f, -60f, -160f), floatArrayOf(92f, -70f, 140f), floatArrayOf(-110f, 10f, 200f), floatArrayOf(112f, 4f, -220f),
    floatArrayOf(-54f, -96f, 90f), floatArrayOf(48f, -100f, -90f), floatArrayOf(-80f, 64f, 120f), floatArrayOf(84f, 60f, -140f),
)
