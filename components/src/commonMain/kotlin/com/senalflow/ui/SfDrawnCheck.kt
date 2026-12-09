package com.senalflow.ui

import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes

/**
 * A check that draws itself once when first shown (st-draw, Remote and FirstRun boards), in the current content color or
 * [tint]. Under reduced motion, or once played ([SfPlayOnce]), it is drawn at once. Decorative: say what it means in text.
 */
@Composable
public fun SfDrawnCheck(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    val drawn = rememberOnce(Unit, tween(SfMotion.CHECK_DRAW_MILLIS, easing = SfMotion.easing), SfMotion.CHECK_DRAW_DELAY_MILLIS)
    Canvas(modifier.size(SfSizes.icon)) {
        if (drawn.value > 0f) drawCheck(tint, drawn.value, Offset.Zero, size.minDimension / 24, 2.2f, 1f)
    }
}

/** The boards' check, M5 12 l5 5 9 -10 in a 24-unit box of [unit] px at [origin], drawn up to [drawn] of its length. */
internal fun DrawScope.drawCheck(color: Color, drawn: Float, origin: Offset, unit: Float, stroke: Float, alpha: Float) {
    val full = Path().apply {
        moveTo(origin.x + 5 * unit, origin.y + 12 * unit)
        lineTo(origin.x + 10 * unit, origin.y + 17 * unit)
        lineTo(origin.x + 19 * unit, origin.y + 7 * unit)
    }
    val measure = PathMeasure().apply { setPath(full, false) }
    val part = Path().also { measure.getSegment(0f, measure.length * drawn, it, true) }
    drawPath(part, color, alpha, Stroke(stroke * unit, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
