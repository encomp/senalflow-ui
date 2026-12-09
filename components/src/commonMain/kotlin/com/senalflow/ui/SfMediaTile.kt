package com.senalflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.senalflow.ui.tokens.SfColors
import com.senalflow.ui.tokens.SfSizes

/**
 * Placeholder art for a show (Remote and StartTitle boards): a teal-to-coral tile, the same in both themes, with an
 * optional [badge] in its bottom-right corner, such as a running time. Size it with [modifier]; the default is the
 * Remote board's. Decorative: hidden from accessibility, so say the badge's facts in text too.
 */
@Composable
public fun SfMediaTile(badge: String?, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(SfSizes.mediaTileWidth, SfSizes.mediaTileHeight)
            .clip(RoundedCornerShape(SfSizes.mediaTileCorner))
            .drawBehind {
                // CSS linear-gradient(135deg): at 45 degrees toward the bottom right, its ends level with the two corners.
                val half = (size.width + size.height) / 4
                drawRect(
                    Brush.linearGradient(
                        *SfColors.placeholderArtStops.zip(SfColors.placeholderArt).toTypedArray(),
                        start = center - Offset(half, half),
                        end = center + Offset(half, half),
                    ),
                )
            }
            .padding(SfSizes.mediaTileInset)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.BottomEnd,
    ) {
        if (badge != null) {
            Text(
                badge,
                Modifier.background(SfColors.artBadge, MaterialTheme.shapes.extraSmall).padding(horizontal = SfSizes.mediaTileInset),
                color = SfColors.onArtBadge,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis, // large font settings: "47 m…" rather than a clipped badge
            )
        }
    }
}
