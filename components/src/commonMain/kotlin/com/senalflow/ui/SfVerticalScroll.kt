package com.senalflow.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.composed
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * [verticalScroll] that shows there is more: the content fades out over [SfSizes.scrollFade] at each edge that can
 * still scroll (state, so it stays under reduced motion), and a thin thumb is drawn while scrolling, fading out over
 * [SfMotion.STATE_CHANGE_MILLIS] after it stops (at once under reduced motion). Size it (a weight, a height) like any
 * scrolling column; the thumb and fade are drawn inside its bounds.
 */
public fun Modifier.sfVerticalScroll(state: ScrollState): Modifier = composed {
    val reduced = LocalSfReducedMotion.current
    val thumb = MaterialTheme.colorScheme.onSurfaceVariant
    val thumbAlpha = remember { Animatable(0f) }
    val scrolling = state.isScrollInProgress
    LaunchedEffect(scrolling, reduced) {
        if (scrolling || reduced) thumbAlpha.snapTo(if (scrolling) 1f else 0f) else thumbAlpha.animateTo(0f, tween(SfMotion.STATE_CHANGE_MILLIS, easing = SfMotion.easing))
    }
    this
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen } // the fade erases content only, not the page behind
        .drawWithContent {
            drawContent()
            val fade = SfSizes.scrollFade.toPx()
            val value = state.value.toFloat()
            val max = state.maxValue.toFloat()
            // Ramps in with the scroll, so the fade grows from nothing instead of popping in.
            val top = minOf(fade, value)
            val bottom = minOf(fade, max - value)
            if (top > 0f) drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black), 0f, top), size = Size(size.width, top), blendMode = BlendMode.DstIn)
            if (bottom > 0f) drawRect(
                Brush.verticalGradient(listOf(Color.Black, Color.Transparent), size.height - bottom, size.height),
                Offset(0f, size.height - bottom), Size(size.width, bottom), blendMode = BlendMode.DstIn,
            )
            if (max > 0f && thumbAlpha.value > 0f) {
                val h = size.height * size.height / (size.height + max)
                val w = SfSizes.scrollThumbWidth.toPx()
                drawRoundRect(
                    thumb.copy(alpha = THUMB_ALPHA * thumbAlpha.value),
                    Offset(size.width - w - SfSpacing.xs.toPx(), value / max * (size.height - h)), Size(w, h), CornerRadius(w / 2),
                )
            }
        }
        .verticalScroll(state)
}

private const val THUMB_ALPHA = 0.8f
