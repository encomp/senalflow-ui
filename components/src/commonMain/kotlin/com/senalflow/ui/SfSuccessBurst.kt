package com.senalflow.ui

import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes

/**
 * The success badge (AgentSetup board): a check in a round badge that pops in and draws itself, and a ring going
 * out, played once when first shown ([SfMotion.SUCCESS_MILLIS]). No confetti (spec 7). Under reduced motion only the finished
 * badge shows. The ring draws outside its bounds, so leave room around it. Decorative: say the success in text.
 */
@Composable
public fun SfSuccessBurst(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val time = rememberOnce(Unit, tween(SfMotion.SUCCESS_MILLIS, easing = LinearEasing))
    Canvas(modifier.size(SfSizes.successBadge).clearAndSetSemantics {}) {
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
        // st-pop on the badge, then st-draw on the check from 200 ms for 520 ms.
        val pop = pop(window(ms, 0, SfMotion.POP_MILLIS) ?: 1f)
        rotate(pop.rotation, c) {
            scale(pop.scale, c) {
                drawCircle(colors.primaryContainer, r, c, pop.alpha)
                val drawn = e.transform(window(ms, CHECK_DELAY_MILLIS, CHECK_MILLIS) ?: if (ms < CHECK_DELAY_MILLIS) 0f else 1f)
                if (drawn > 0f) drawCheck(colors.primary, drawn, Offset(c.x - 22 * u, c.y - 22 * u), 44 * u / 24, 2.4f, pop.alpha)
            }
        }
    }
}

/** Linear progress 0..1 of a window starting at [start] ms lasting [length] ms, or null outside it. */
private fun window(ms: Float, start: Int, length: Int): Float? =
    ((ms - start) / length).takeIf { it in 0f..1f }

// The AgentSetup board's timeline in ms (SfMotion.SUCCESS_MILLIS is the whole of it).
private const val RING_MILLIS = 900
private const val CHECK_DELAY_MILLIS = 200
private const val CHECK_MILLIS = 520
