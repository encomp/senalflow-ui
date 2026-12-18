package com.senalflow.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import com.senalflow.ui.tokens.SfMotion
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** A row's highlight now: [tint] 0..1 toward the primary container, [scale] of the one bump. */
internal class SfListItemHighlight(val tint: Float, val scale: Float)

/**
 * One shot per false-to-true of [highlight] (and on first composition when true): the tint comes in over
 * [SfMotion.STATE_CHANGE_LONG_MILLIS], the row bumps once to 1.03 over [SfMotion.POP_MILLIS], and the tint fades out
 * [SfMotion.SUCCESS_HOLD_MILLIS] after the start. Reduced motion: the tint shows at once and fades, no bump.
 */
@Composable
internal fun rememberListItemHighlight(highlight: Boolean): SfListItemHighlight {
    val reduced = sfReducedMotion()
    val tint = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    LaunchedEffect(highlight, reduced) {
        if (!highlight) {
            tint.snapTo(0f); scale.snapTo(1f)
            return@LaunchedEffect
        }
        coroutineScope {
            launch { if (reduced) tint.snapTo(1f) else tint.animateTo(1f, tween(SfMotion.STATE_CHANGE_LONG_MILLIS, easing = SfMotion.easing)) }
            if (!reduced) launch {
                scale.animateTo(BUMP, tween(SfMotion.POP_MILLIS / 2, easing = SfMotion.easing))
                scale.animateTo(1f, tween(SfMotion.POP_MILLIS / 2, easing = SfMotion.easing))
            }
            delay(SfMotion.SUCCESS_HOLD_MILLIS.toLong())
            tint.animateTo(0f, tween(SfMotion.STATE_CHANGE_LONG_MILLIS, easing = SfMotion.easing))
        }
    }
    return SfListItemHighlight(tint.value, scale.value)
}

private const val BUMP = 1.03f

/**
 * [SfListItem]'s highlight for a row that is not an SfListItem: tints this element toward the primary container in [shape],
 * bumps it once and fades the tint, each time [highlight] turns true (see [rememberListItemHighlight]). Reduced motion: the
 * tint shows at once and fades, no bump. Adds no semantics.
 */
@Composable
public fun Modifier.sfHighlight(highlight: Boolean, shape: Shape = MaterialTheme.shapes.medium): Modifier {
    val hl = rememberListItemHighlight(highlight)
    val tint = MaterialTheme.colorScheme.primaryContainer
    // drawBehind, not background: background adds Shape and BackgroundColor semantics.
    return graphicsLayer { scaleX = hl.scale; scaleY = hl.scale }
        .drawBehind { drawOutline(shape.createOutline(size, layoutDirection, this), tint.copy(alpha = hl.tint)) }
}
