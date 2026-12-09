package com.senalflow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes

/** Which way an [SfSkipButton] moves playback. */
public enum class SfSkipDirection { Back, Forward }

/**
 * A 10-second skip beside the play button (Remote board): a card-colored circle with a circular arrow around "10";
 * Forward is Back's mirror. A press shrinks it to 0.9 and turns it 30 degrees the arrow's way in [SfMotion.PRESS_MILLIS].
 * Disabled is faded like the offline frame. [contentDescription] names the action, such as "Back 10 seconds".
 */
@Composable
public fun SfSkipButton(
    direction: SfSkipDirection,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val spec = if (LocalSfReducedMotion.current) snap() else tween<Float>(SfMotion.PRESS_MILLIS, easing = SfMotion.easing)
    val press by animateFloatAsState(if (pressed) 1f else 0f, spec, label = "press")
    val spin = if (direction == SfSkipDirection.Back) -PRESS_TURN else PRESS_TURN
    Surface(
        onClick = onClick,
        modifier = modifier.size(SfSizes.skipButton).alpha(if (enabled) 1f else DISABLED_ALPHA)
            .semantics { this.contentDescription = contentDescription }
            .graphicsLayer {
                // st-skip:active: scale(0.9) rotate(±30deg).
                val s = lerp(1f, PRESSED_SCALE, press)
                scaleX = s
                scaleY = s
                rotationZ = spin * press
            },
        enabled = enabled,
        shape = CircleShape,
        color = colors.surfaceContainer,
        contentColor = colors.primary,
        interactionSource = interaction,
    ) {
        Box(contentAlignment = Alignment.Center) { SkipIcon(direction == SfSkipDirection.Forward, colors.primary) }
    }
}

/** The board's 34-unit SVG: an arrow circling counterclockwise (mirrored for forward) around a bold "10". */
@Composable
private fun SkipIcon(mirrored: Boolean, color: Color) {
    val measurer = rememberTextMeasurer()
    val digitsSize = with(LocalDensity.current) { (SfSizes.skipIcon * (DIGITS / UNITS)).toSp() } // fixed: not scaled with the font setting
    val style = TextStyle(fontFamily = MaterialTheme.typography.labelLarge.fontFamily, fontWeight = FontWeight.ExtraBold, fontSize = digitsSize)
    Canvas(Modifier.size(SfSizes.skipIcon)) {
        val u = size.minDimension / UNITS
        withTransform({
            scale(u, u, pivot = Offset.Zero)
            if (mirrored) scale(-1f, 1f, pivot = Offset(UNITS / 2, UNITS / 2))
        }) {
            drawPath(arc, color, style = Stroke(ARC_STROKE, cap = StrokeCap.Round))
            drawPath(head, color)
        }
        val text = measurer.measure("10", style)
        drawText(text, color, Offset(UNITS / 2 * u - text.size.width / 2f, BASELINE * u - text.firstBaseline))
    }
}

private val arc = PathParser().parsePathString("M17 6a11 11 0 1 1-10.4 7.4").toPath()
private val head = PathParser().parsePathString("M17 1.5v9l-5-4.5z").toPath()
private const val UNITS = 34f
private const val DIGITS = 10f
private const val BASELINE = 21.5f
private const val ARC_STROKE = 2.4f
private const val PRESSED_SCALE = 0.9f
private const val PRESS_TURN = 30f
