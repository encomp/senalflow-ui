package com.senalflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import com.senalflow.ui.tokens.SfColors
import com.senalflow.ui.tokens.SfSizes

/**
 * Placeholder art for a show (Remote and StartTitle boards): a teal-to-coral tile, the same in both themes, with an
 * optional [badge] in its bottom-right corner, such as a running time. Size it with [modifier]; the default is the
 * Remote board's, and it grows to fit the badge at large font sizes. Decorative: hidden from accessibility, so say the badge's facts in text too.
 * [saved] adds the AlreadySaved board's round teal check on the bottom-right corner, sitting a little past it (so leave
 * the tile unclipped), and popping in once ([SfEnter.Pop]); the caller's text says "In your Shows". It takes the corner a
 * [badge] would use, so pass a null [badge] with it.
 */
@Composable
public fun SfMediaTile(badge: String?, modifier: Modifier = Modifier, saved: Boolean = false) {
    // The caller's size reaches the tile through the min constraints; the check badge undoes them with wrapContentSize.
    Box(modifier.clearAndSetSemantics {}, propagateMinConstraints = true) {
        Box(
            Modifier
                .defaultMinSize(SfSizes.mediaTileWidth, SfSizes.mediaTileHeight)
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
                .padding(SfSizes.mediaTileInset),
            contentAlignment = Alignment.BottomEnd,
        ) {
            if (badge != null) {
                Text(
                    badge,
                    Modifier.background(SfColors.artBadge, MaterialTheme.shapes.extraSmall).padding(horizontal = SfSizes.mediaTileInset),
                    color = SfColors.onArtBadge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
        if (saved) SavedBadge(Modifier.align(Alignment.BottomEnd).wrapContentSize(Alignment.BottomEnd).offset(SfSizes.mediaTileSavedOut, SfSizes.mediaTileSavedOut))
    }
}

/** Board A1: a teal disc with the on-teal check, ringed in the colour behind it (the card's, else the screen's). */
@Composable
private fun SavedBadge(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val ring = LocalSfCardColor.current.takeOrElse { colors.background }
    Box(
        modifier
            .sfEnter(kind = SfEnter.Pop)
            .size(SfSizes.mediaTileSavedBadge)
            .background(colors.primary, CircleShape)
            .border(SfSizes.border, ring, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        SfIconImage(SfIcon.Check, null, Modifier.size(SfSizes.mediaTileSavedCheck), colors.onPrimary)
    }
}
