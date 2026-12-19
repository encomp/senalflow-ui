package com.senalflow.ui

import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes

/**
 * Online is a filled primary dot with a ping ring going out from it ([SfMotion.ping], drawn outside the dot's bounds);
 * it pings only while [live] (a still teal dot otherwise, so a screen keeps one loop); offline is a hollow muted ring (Main board). [contentDescription] is read by TalkBack.
 */
@Composable
public fun SfStatusDot(online: Boolean, modifier: Modifier = Modifier, contentDescription: String, live: Boolean = online) {
    val colors = MaterialTheme.colorScheme
    val gate = rememberLoopGate()
    val ping = rememberLoop(SfMotion.ping, rest = 1f, run = steady(gate.running(online && live)))
    Canvas(modifier.then(gate.modifier).size(SfSizes.statusDot).clearAndSetSemantics { this.contentDescription = contentDescription }) {
        if (online) {
            // st-ping: scale 1 to 2.8 while fading 0.55 to 0; at rest (1) it is gone.
            val p = ping.value
            drawCircle(colors.primary, radius = size.minDimension / 2 * lerp(1f, 2.8f, p), alpha = lerp(0.55f, 0f, p))
            drawCircle(colors.primary)
        } else {
            val stroke = 2.dp.toPx()
            drawCircle(colors.onSurfaceVariant, radius = (size.minDimension - stroke) / 2, style = Stroke(stroke))
        }
    }
}
