package com.senalflow.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfSizes

/** Online is a filled primary dot; offline is a hollow muted ring (Main board). [contentDescription] is read by TalkBack. */
@Composable
public fun SfStatusDot(online: Boolean, modifier: Modifier = Modifier, contentDescription: String) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier.size(SfSizes.statusDot).semantics { this.contentDescription = contentDescription }) {
        if (online) {
            drawCircle(colors.primary)
        } else {
            val stroke = 2.dp.toPx()
            drawCircle(colors.onSurfaceVariant, radius = (size.minDimension - stroke) / 2, style = Stroke(stroke))
        }
    }
}
