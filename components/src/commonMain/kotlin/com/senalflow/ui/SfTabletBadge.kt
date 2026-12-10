package com.senalflow.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfSizes

/** What a tablet badge says: the app is on that tablet, it is not, or nobody has checked yet. */
public enum class SfBadgeKind { CanPlay, Missing, Unknown }

/**
 * A tablet's first letter in a circle (Main board): [SfBadgeKind.CanPlay] is outlined in the primary color,
 * [SfBadgeKind.Missing] is dashed, [SfBadgeKind.Unknown] is a quiet solid outline. [contentDescription] says the
 * same in words, such as "Ethan: can play".
 */
@Composable
public fun SfTabletBadge(letter: String, kind: SfBadgeKind, contentDescription: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val stroke = SfSizes.border
    val ring = when (kind) {
        SfBadgeKind.CanPlay -> Modifier.border(stroke, colors.primary, CircleShape)
        SfBadgeKind.Unknown -> Modifier.border(stroke, colors.outlineVariant, CircleShape)
        SfBadgeKind.Missing -> Modifier.drawBehind {
            val w = stroke.toPx()
            val dash = 3.dp.toPx()
            drawCircle(
                colors.onSurfaceVariant,
                radius = (size.minDimension - w) / 2,
                style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
            )
        }
    }
    Box(
        modifier.size(SfSizes.tabletBadge).then(ring).clearAndSetSemantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        // Letter in dp whatever the font scale, so the letter always fits the 24 dp circle.
        val base = MaterialTheme.typography.labelSmall
        val (letterSize, lineHeight) = with(LocalDensity.current) { SfSizes.tabletBadgeLetter.toSp() to base.lineHeight.value.dp.toSp() }
        Text(
            letter,
            color = if (kind == SfBadgeKind.CanPlay) colors.primary else colors.onSurfaceVariant,
            // Fixed size: the circle does not grow with the font setting.
            style = base.copy(fontSize = letterSize, lineHeight = lineHeight, fontWeight = FontWeight.ExtraBold),
        )
    }
}
