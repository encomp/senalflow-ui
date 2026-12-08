package com.senalflow.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfSizes

/** Most tablets drawn; callers show the rest as a "+N" badge and put offline tablets among the drawn ones. */
public const val SF_LINK_MAX_TABLETS: Int = 3

/**
 * The shared link motif (LinkStates board): the phone on the left, a dotted line to each tablet on the right.
 * [linked] has one entry per drawn tablet, true when it is linked; coral dots sit only on linked lines.
 * An empty list draws one outline tablet with a plus. Decorative: the text beside it says the state.
 */
// shortcut: the coral dots are drawn still, not travelling (SfMotion.linkDot); animate them in tier 1.
@Composable
public fun SfLinkIllustration(linked: List<Boolean>, modifier: Modifier = Modifier) {
    val tablets = linked.take(SF_LINK_MAX_TABLETS)
    val colors = MaterialTheme.colorScheme
    val height = if (tablets.size > 2) SfSizes.linkIllustrationTall else SfSizes.linkIllustration
    Canvas(modifier.fillMaxWidth().height(height)) {
        // Board units are dp: the phone is 36x64 at x 4, each tablet 62x38 at the right edge, 42 apart.
        val u = 1.dp.toPx()
        val phoneTop = size.height / 2 - 32 * u
        val tabletLeft = size.width - 66 * u
        val count = maxOf(tablets.size, 1)
        val firstTabletTop = (size.height - (count - 1) * 42 * u - 38 * u) / 2
        val lineStart = Offset(46 * u, size.height / 2)
        for (i in 0 until count) {
            val top = firstTabletTop + i * 42 * u
            val end = Offset(tabletLeft - 6 * u, top + 19 * u)
            val isLinked = tablets.getOrNull(i) == true
            val lineColor = if (isLinked || tablets.isEmpty()) colors.outline else colors.surfaceVariant
            drawLine(lineColor, lineStart, end, 2 * u, StrokeCap.Round, PathEffect.dashPathEffect(floatArrayOf(3 * u, 6 * u)))
            if (isLinked) {
                for (f in floatArrayOf(0.25f, 0.5f, 0.75f)) drawCircle(colors.tertiary, 4.5f * u, lineStart + (end - lineStart) * f)
            }
            if (tablets.isEmpty()) {
                drawRoundRect(
                    colors.outline, Offset(tabletLeft, top), Size(62 * u, 38 * u), CornerRadius(6 * u),
                    style = Stroke(2 * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4 * u, 4 * u))),
                )
                val c = Offset(tabletLeft + 31 * u, top + 19 * u)
                drawLine(colors.onSurfaceVariant, c - Offset(0f, 7 * u), c + Offset(0f, 7 * u), 2 * u, StrokeCap.Round)
                drawLine(colors.onSurfaceVariant, c - Offset(7 * u, 0f), c + Offset(7 * u, 0f), 2 * u, StrokeCap.Round)
            } else {
                device(
                    Offset(tabletLeft, top), Size(62 * u, 38 * u), 6 * u,
                    if (isLinked) colors.primary else colors.outline, colors.surfaceContainer,
                )
                val screen = if (isLinked) colors.primaryContainer else colors.surfaceContainerHigh
                drawRoundRect(screen, Offset(tabletLeft + 6 * u, top + 6 * u), Size(50 * u, 26 * u), CornerRadius(3 * u))
                if (isLinked) {
                    val p = Offset(tabletLeft + 27 * u, top + 13 * u)
                    drawPath(Path().apply { moveTo(p.x, p.y); lineTo(p.x + 9 * u, p.y + 6 * u); lineTo(p.x, p.y + 12 * u); close() }, colors.primary)
                }
            }
        }
        device(Offset(4 * u, phoneTop), Size(36 * u, 64 * u), 8 * u, colors.primary, colors.surfaceContainer)
        drawRoundRect(colors.outline, Offset(16 * u, phoneTop + 5 * u), Size(12 * u, 2.5f * u), CornerRadius(1.25f * u))
        drawRoundRect(colors.primaryContainer, Offset(11 * u, phoneTop + 20 * u), Size(22 * u, 22 * u), CornerRadius(3 * u))
    }
}

private fun DrawScope.device(topLeft: Offset, size: Size, radius: Float, stroke: Color, fill: Color) {
    drawRoundRect(fill, topLeft, size, CornerRadius(radius))
    drawRoundRect(stroke, topLeft, size, CornerRadius(radius), style = Stroke(2.5f.dp.toPx()))
}
