package com.senalflow.ui

import androidx.compose.foundation.Canvas
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSpacing

/**
 * A frame for something to scan, such as a QR (Pair board): a coral scan line glides down over [content] and back
 * ([SfMotion.scan]) while it is on screen and [scanning]. Under reduced motion there is no line.
 */
@Composable
public fun SfScanFrame(modifier: Modifier = Modifier, scanning: Boolean = true, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val gate = rememberLoopGate()
    val run = gate.running(scanning)
    val scan = rememberLoop(SfMotion.scan, rest = 0f, run = run)
    Box(modifier.then(gate.modifier).clip(MaterialTheme.shapes.small)) {
        Box(Modifier.padding(SfSpacing.s)) { content() }
        // The line over the content is decoration, out of the accessibility tree; the content stays readable.
        Canvas(Modifier.matchParentSize().clearAndSetSemantics {}) {
            if (!run) return@Canvas
            // Board units are dp: a 3 dp line, 8 dp in from each side, with a soft glow.
            val u = 1.dp.toPx()
            val y = scan.value * (size.height - 3 * u)
            drawRoundRect(colors.tertiary, Offset(4 * u, y - 4 * u), Size(size.width - 8 * u, 11 * u), CornerRadius(6 * u), alpha = 0.25f)
            drawRoundRect(colors.tertiary, Offset(8 * u, y), Size(size.width - 16 * u, 3 * u), CornerRadius(2 * u))
        }
    }
}
