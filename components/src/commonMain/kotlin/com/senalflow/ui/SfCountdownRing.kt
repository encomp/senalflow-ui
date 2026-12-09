package com.senalflow.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.senalflow.ui.tokens.SfSizes

/**
 * A small ring that drains as time runs out (Pair board): [fractionLeft] 1 is full, 0 is empty. Callers update it
 * every second; a step is too small to see, so it needs no animation. Decorative: the text beside it says the time.
 */
@Composable
public fun SfCountdownRing(fractionLeft: Float, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier.size(SfSizes.countdownRing)) {
        val stroke = SfSizes.countdownStroke.toPx()
        val inset = stroke / 2
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)
        drawArc(colors.surfaceVariant, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
        // From twelve o'clock, clockwise; the drained part comes off the start.
        val left = fractionLeft.coerceIn(0f, 1f)
        drawArc(colors.primary, -90f + 360f * (1 - left), 360f * left, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
    }
}
