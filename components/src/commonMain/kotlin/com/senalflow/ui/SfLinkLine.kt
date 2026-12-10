package com.senalflow.ui

import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion

/**
 * A short dotted line with coral dots travelling along it ([SfMotion.linkDot]): a link being made, such as
 * "Waiting for the tablet" on the Pair board. Decorative; the text beside it says what is happening.
 */
@Composable
public fun SfLinkLine(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val gate = rememberLoopGate()
    val run = gate.running(true)
    val dots = List(DOTS) { rememberLoop(SfMotion.linkDot(it), rest = (it + 1f) / (DOTS + 1), run = run) }
    // Board units are dp: 60x12, the line from x 6 to 54, dots of radius 3.5.
    Canvas(modifier.then(gate.modifier).size(60.dp, 12.dp).clearAndSetSemantics {}) {
        val u = 1.dp.toPx()
        val start = Offset(6 * u, size.height / 2)
        val end = Offset(54 * u, size.height / 2)
        drawLine(colors.outline, start, end, 2 * u, StrokeCap.Round, PathEffect.dashPathEffect(floatArrayOf(3 * u, 6 * u)))
        for (dot in dots) {
            val p = dot.value
            drawCircle(colors.tertiary, 3.5f * u, start + (end - start) * p, minOf(1f, p / FADE, (1 - p) / FADE).coerceIn(0f, 1f))
        }
    }
}

private const val DOTS = 3
private const val FADE = 0.15f
