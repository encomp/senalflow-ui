package com.senalflow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes

/**
 * The Remote board's equalizer (st-eq): four coral bars rising and falling out of step while [active]. Inactive, they
 * sink to a low grey row. Under reduced motion, or when [still] (a screen that already has its one moving thing), active
 * bars stand still at full height in the active colour, as the board does. Decorative:
 * hidden from accessibility, so say what is playing in text.
 */
@Composable
public fun SfLevelBars(active: Boolean, modifier: Modifier = Modifier, still: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val gate = rememberLoopGate()
    val moving = steady(gate.running(active && !still))
    val bars = List(BARS) { rememberLoop(SfMotion.levelBar(it), rest = 1f, run = moving) }
    // The board's 300 ms change of height and color between active and inactive.
    val on by animateFloatAsState(if (active) 1f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "active")
    val width = SfSizes.levelBarWidth * BARS + SfSizes.levelBarGap * (BARS - 1)
    Canvas(modifier.then(gate.modifier).size(width, SfSizes.levelBarHeight).clearAndSetSemantics {}) {
        val w = SfSizes.levelBarWidth.toPx()
        val step = w + SfSizes.levelBarGap.toPx()
        val color = lerpColor(colors.outline, colors.tertiary, on)
        bars.forEachIndexed { i, bar ->
            val height = lerp(INACTIVE_HEIGHT, lerp(LOW, 1f, bar.value), on)
            scale(1f, height, pivot = Offset(i * step + w / 2, size.height)) {
                drawRoundRect(color, Offset(i * step, 0f), Size(w, size.height), CornerRadius(w / 2))
            }
        }
    }
}

private const val BARS = 4
private const val LOW = 0.3f
private const val INACTIVE_HEIGHT = 0.28f
