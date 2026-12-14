package com.senalflow.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/** Filled is the main action; Tonal a quiet one (Cancel); Danger a red outline (Remove); Text a link (back to a list). */
public enum class SfButtonVariant { Filled, Tonal, Danger, Text }

/** A button at least 48 dp tall (also the touch target), 14 dp corners, with an optional leading [icon]. A press shrinks it a little (st-press). */
@Composable
public fun SfButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: SfButtonVariant = SfButtonVariant.Filled,
    icon: SfIcon? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) PRESSED_SCALE else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "press")
    val m = modifier.graphicsLayer {
        scaleX = press
        scaleY = press
    }.heightIn(min = SfSizes.minTouchTarget)
    val shape = MaterialTheme.shapes.medium
    val colors = MaterialTheme.colorScheme
    val padding = PaddingValues(horizontal = if (variant == SfButtonVariant.Text) SfSpacing.s else SfSpacing.l)
    val label: @Composable () -> Unit = {
        if (icon != null) {
            SfIconImage(icon, null, Modifier.size(SfSizes.icon))
            Spacer(Modifier.width(SfSpacing.s))
        }
        Text(text)
    }
    when (variant) {
        SfButtonVariant.Filled -> SfContentRipple { Button(onClick, m, enabled, shape, contentPadding = padding, interactionSource = interaction) { label() } }
        SfButtonVariant.Tonal -> Button(
            onClick, m, enabled, shape,
            colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceContainerHigh, contentColor = colors.onSurface),
            contentPadding = padding,
            interactionSource = interaction,
        ) { label() }
        SfButtonVariant.Danger -> SfContentRipple { OutlinedButton(
            onClick, m, enabled, shape,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
            border = BorderStroke(SfSizes.border, if (enabled) colors.error else colors.outline),
            contentPadding = padding,
            interactionSource = interaction,
        ) { label() } }
        SfButtonVariant.Text -> TextButton(onClick, m, enabled, shape, contentPadding = padding, interactionSource = interaction) { label() }
    }
}

private const val PRESSED_SCALE = 0.96f
