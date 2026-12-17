package com.senalflow.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * A card row: optional [leading] icon on a tile (teal when [leadingActive], grey otherwise), headline,
 * optional supporting line (crossfading when it changes), optional trailing content (under the text above 150 % font). Tappable when [onClick] is set.
 * [leadingTone] Warning paints the tile amber. [leadingText] draws a letter on the tile when [leading] is null; [leadingImage]
 * (an app icon, no tile) wins over both. [highlight] tints the row, bumps it once and fades the tint (see [rememberListItemHighlight]).
 * [minHeight] is the row's least height.
 */
@Composable
public fun SfListItem(
    headline: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    leading: SfIcon? = null,
    leadingActive: Boolean = true,
    leadingTone: SfCardTone = SfCardTone.Default,
    highlight: Boolean = false,
    leadingText: String? = null,
    leadingImage: ImageBitmap? = null,
    minHeight: Dp = SfSizes.listItemMinHeight,
) {
    val colors = MaterialTheme.colorScheme
    val hl = rememberListItemHighlight(highlight)
    // At large font sizes trailing content squeezes the text to a sliver: it moves under the text instead.
    val trailingBelow = trailing != null && LocalDensity.current.fontScale > 1.5f
    val row: @Composable () -> Unit = {
        Row(
            Modifier.fillMaxWidth().heightIn(min = if (onClick != null) maxOf(minHeight, SfSizes.minTouchTarget) else minHeight).padding(horizontal = SfSpacing.m, vertical = SfSpacing.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SfSpacing.m),
        ) {
            when {
                leadingImage != null -> Image(
                    leadingImage, null,
                    Modifier.size(SfSizes.listItemImageTile).clip(MaterialTheme.shapes.large),
                    contentScale = ContentScale.Crop,
                )
                leading != null || leadingText != null -> {
                    val tile = if (leadingTone == SfCardTone.Warning) sfCardColors(leadingTone)
                    else if (leadingActive) colors.primaryContainer to colors.primary
                    else colors.surfaceContainerHigh to colors.onSurfaceVariant
                    // The tile grows with a big letter (200 % font) instead of clipping it.
                    Box(Modifier.defaultMinSize(SfSizes.iconTile, SfSizes.iconTile).background(tile.first, MaterialTheme.shapes.small), contentAlignment = Alignment.Center) {
                        if (leading != null) SfIconImage(leading, null, Modifier.size(SfSizes.icon), tile.second)
                        else Text(leadingText.orEmpty(), style = MaterialTheme.typography.titleMedium, color = tile.second)
                    }
                }
            }
            Column(Modifier.weight(1f)) {
                Text(headline, style = MaterialTheme.typography.titleMedium)
                // A changed line crosses over; the headline stays put.
                SfCrossfade(supporting) { line ->
                    if (line != null) Text(line, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (trailingBelow) Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { trailing?.invoke() }
            }
            if (!trailingBelow) trailing?.invoke()
        }
    }
    val bumped = modifier.graphicsLayer { scaleX = hl.scale; scaleY = hl.scale }
    val container = lerp(colors.surfaceContainer, colors.primaryContainer, hl.tint)
    if (onClick != null) {
        Surface(onClick, bumped, shape = MaterialTheme.shapes.large, color = container, content = row)
    } else {
        Surface(bumped, shape = MaterialTheme.shapes.large, color = container, content = row)
    }
}
