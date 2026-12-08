package com.senalflow.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.drawscope.Stroke
import com.senalflow.ui.tokens.SfSizes

/**
 * The big coral play/pause button inside its ring (Remote board). Shows the pause icon while [playing];
 * [contentDescription] names the action (Play or Pause).
 * Disabled is the grey, faded look of the offline frame.
 */
// shortcut: static; the idle breathing, halo and progress arc are not animated yet, add with SfMotion.breathe in tier 1.
@Composable
public fun SfPlayButton(
    playing: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.size(SfSizes.playRing).alpha(if (enabled) 1f else DISABLED_ALPHA), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = SfSizes.playRingStroke.toPx()
            drawCircle(colors.surfaceContainerHigh, radius = size.minDimension / 2 - stroke, style = Stroke(stroke))
        }
        Surface(
            onClick = onClick,
            modifier = Modifier.size(SfSizes.playButton),
            enabled = enabled,
            shape = CircleShape,
            color = if (enabled) colors.tertiaryContainer else colors.outline,
            contentColor = colors.onTertiaryContainer,
        ) {
            Box(contentAlignment = Alignment.Center) {
                SfIconImage(
                    if (playing) SfIcon.Pause else SfIcon.Play,
                    contentDescription = contentDescription,
                    modifier = Modifier.size(SfSizes.playIcon),
                )
            }
        }
    }
}

private const val DISABLED_ALPHA = 0.4f
