package com.senalflow.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes

/**
 * A dashed outline where the next show will go (ShowsEmpty board), with a plus in the middle. While [breathing] it
 * swells to 1.05 and back ([SfMotion.breathe]); off screen, under reduced motion, or with [breathing] false it is still.
 * Decorative: TalkBack skips it.
 */
@Composable
public fun SfEmptyTile(modifier: Modifier = Modifier, breathing: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    val gate = rememberLoopGate()
    val breathe = rememberLoop(SfMotion.breathe, rest = 0f, run = steady(gate.running(breathing)))
    Box(
        modifier
            .then(gate.modifier)
            .fillMaxWidth()
            .height(SfSizes.emptyTileHeight)
            .graphicsLayer {
                val s = lerp(1f, BREATHE_SCALE, breathe.value)
                scaleX = s
                scaleY = s
            }
            .drawBehind {
                val w = SfSizes.border.toPx()
                val dash = SfSizes.emptyTileDash.toPx()
                drawRoundRect(
                    colors.outlineVariant,
                    topLeft = Offset(w / 2, w / 2),
                    size = Size(size.width - w, size.height - w),
                    cornerRadius = CornerRadius(SfSizes.titleTileCorner.toPx() - w / 2),
                    style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
                )
            }
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        SfIconImage(SfIcon.Add, null, Modifier.size(SfSizes.icon), colors.outline)
    }
}

private const val BREATHE_SCALE = 1.05f
