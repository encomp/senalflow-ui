package com.senalflow.ui

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion

/**
 * The trip's route (Trip and TripReady boards): a 4 dp track with the `primary` part drawn to [progress] (0..1), a start
 * dot and a pin. A change of [progress] runs over [SfMotion.MORPH_MILLIS]. When [ready] is true the line runs to 1,
 * the pin fills `primary` and bumps as the line arrives. Reduced motion jumps. No loop. Decorative: the text beside it
 * says the state.
 */
@Composable
public fun SfRouteLine(progress: Float, ready: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val spec: AnimationSpec<Float> = if (LocalSfReducedMotion.current) snap() else tween(SfMotion.MORPH_MILLIS, easing = SfMotion.easing)
    val drawn = animateFloatAsState(if (ready) 1f else progress.coerceIn(0f, 1f), spec)
    val arrived by remember(ready) { derivedStateOf { ready && drawn.value >= 1f } }
    BoxWithConstraints(modifier.fillMaxWidth().aspectRatio(BOX_W / BOX_H).clearAndSetSemantics {}) {
        val scale = maxWidth.value / BOX_W
        Canvas(Modifier.fillMaxWidth().aspectRatio(BOX_W / BOX_H).drawWithCache {
            val u = 1.dp.toPx()
            val k = size.width / BOX_W
            val path = Path().apply {
                moveTo(8 * k, 24 * k)
                cubicTo(70 * k, 4 * k, 130 * k, 34 * k, 200 * k, 16 * k)
                // The board's "S": the first control point mirrors the last one.
                cubicTo(270 * k, -2 * k, 290 * k, 4 * k, 330 * k, 14 * k)
            }
            val measure = PathMeasure().apply { setPath(path, false) }
            val part = Path()
            onDrawBehind {
                val line = Stroke(4 * u, cap = StrokeCap.Round)
                drawPath(path, colors.primaryContainer, style = line)
                part.reset()
                measure.getSegment(0f, measure.length * drawn.value, part, true)
                if (drawn.value > 0f) drawPath(part, colors.primary, style = line)
                drawCircle(colors.primary, 5 * u, Offset(8 * k, 24 * k))
            }
        }) {}
        Canvas(
            Modifier.offset((330 * scale - PIN_OUTER).dp, (14 * scale - PIN_OUTER).dp).size((PIN_OUTER * 2).dp)
                .sfBump(arrived, enabled = arrived),
        ) {
            val u = 1.dp.toPx()
            drawCircle(if (arrived) colors.primary else colors.background, 7 * u)
            drawCircle(if (arrived) colors.primary else colors.outline, 7 * u, style = Stroke(3 * u))
        }
    }
}

private const val BOX_W = 350f
private const val BOX_H = 34f

// The pin's radius 7 plus half its 3 dp ring.
private const val PIN_OUTER = 8.5f
