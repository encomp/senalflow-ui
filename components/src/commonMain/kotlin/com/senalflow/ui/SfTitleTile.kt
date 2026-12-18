package com.senalflow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.senalflow.ui.tokens.SfColors
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing
import com.senalflow.ui.tokens.SfTextSizes

/**
 * A show's tile (Main board): a card with a color band carrying the [title], then [supporting]
 * (the service) and a row of [badges] (see [SfTabletBadge]). [colorIndex] picks one of the six band colors, wrapping.
 * Long text wraps and the tile grows; nothing is cut, except a title past 4 lines (an 80-character name
 * at 200 % font), which ends in an ellipsis so the tile stays shorter than a phone screen; TalkBack still reads all of it. A press shrinks it to 0.96. [selected] draws the primary ring of the wide layout. The whole tile is one button
 * for TalkBack: title, supporting text, then each badge's description. [appIcon], if set, sits on a small surface chip at the top of the
 * art, above the title (an [SfAppIcon]); it is decoration and adds nothing to what TalkBack reads.
 */
@Composable
public fun SfTitleTile(
    title: String,
    supporting: String,
    colorIndex: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    appIcon: (@Composable () -> Unit)? = null,
    badges: @Composable RowScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val tile = SfColors.titleTiles[colorIndex.mod(SfColors.titleTiles.size)]
    val shape = RoundedCornerShape(SfSizes.titleTileCorner)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val spec = if (LocalSfReducedMotion.current) snap() else tween<Float>(SfMotion.PRESS_MILLIS, easing = SfMotion.easing)
    val press by animateFloatAsState(if (pressed) 1f else 0f, spec, label = "press")
    Surface(
        onClick = onClick,
        modifier = modifier
            .graphicsLayer {
                val s = lerp(1f, PRESSED_SCALE, press)
                scaleX = s
                scaleY = s
            }
            .semantics(mergeDescendants = true) { role = Role.Button },
        shape = shape,
        color = colors.surfaceContainer,
        border = if (selected) BorderStroke(SfSizes.titleTileRing, colors.primary) else null, // drawn over the band
        interactionSource = interaction,
    ) {
        Column {
            SfTitleBand(colorIndex) {
                // First in the band, so a longer title pushes the band taller instead of sliding under the chip.
                if (appIcon != null) {
                    Box(
                        Modifier.padding(bottom = SfSpacing.s)
                            .background(colors.surface, RoundedCornerShape(SfSizes.titleTileCorner / 3))
                            .padding(SfSizes.appIconChipPad),
                    ) { appIcon() }
                }
                Text(
                    title,
                    color = tile.onContainer,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = TITLE_MAX_LINES,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = SfTextSizes.tileTitle, fontWeight = FontWeight.ExtraBold),
                )
            }
            Column(Modifier.padding(SfSpacing.s + SfSpacing.xs), verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
                Text(
                    supporting,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = SfTextSizes.tileSupporting, fontWeight = FontWeight.SemiBold),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(SfSizes.titleTileBadgeGap), verticalAlignment = Alignment.CenterVertically, content = badges)
            }
        }
    }
}

private const val PRESSED_SCALE = 0.96f
private const val TITLE_MAX_LINES = 4

/**
 * The colored band of [SfTitleTile], for screens that draw the same band (the Show detail header). Fills with
 * the [colorIndex] pair (wrapping over the six) and sets that pair's text color as the content color, so [SfText]
 * and [SfIcon] inside draw in it. At least the tile band's height; it grows with font size. [content] sits at the bottom.
 */
@Composable
public fun SfTitleBand(colorIndex: Int, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val tile = SfColors.titleTiles[colorIndex.mod(SfColors.titleTiles.size)]
    CompositionLocalProvider(LocalContentColor provides tile.onContainer) {
        Column(
            modifier.fillMaxWidth().heightIn(min = SfSizes.titleTileBand).background(tile.container).padding(SfSpacing.s + SfSpacing.xs),
            verticalArrangement = Arrangement.Bottom,
            content = content,
        )
    }
}
