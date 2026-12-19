package com.senalflow.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * A card row: optional [leading] icon on a tile (teal when [leadingActive], grey otherwise), headline,
 * optional supporting line (crossfading when it changes), optional trailing content (under the text above 150 % font, or when
 * the text beside it would get under 80 dp, as in a narrow grid cell, or under 108 dp with a headline that would wrap).
 * Tappable when [onClick] is set.
 * [leadingTone] Warning paints the tile amber. [leadingText] draws a letter on the tile when [leading] is null; [leadingImage]
 * (an app icon) wins over both. [highlight] tints the row, bumps it once and fades the tint (see [rememberListItemHighlight]).
 * [minHeight] is the row's least height. [leadingImageSize] is the side of the app icon or letter tile (an [SfAppIcon]); Warning also
 * puts a small amber "!" on its corner (decoration: the supporting line says why).
 * A tappable row is a button for screen readers; [onClickLabel] is what TalkBack offers as its action ("Show the shows").
 * [supportingIcon] (decoration, size it yourself, 20 dp) sits before the supporting line, centred on its first line; it stays put when the line crossfades.
 * The highlight plays once each time [highlight] turns true, and again if the row leaves and re-enters composition while it is still
 * true (a scrolled list item): callers clear it after the hold.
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
    leadingImageSize: Dp = SfSizes.listItemImageTile,
    onClickLabel: String? = null,
    supportingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val hl = rememberListItemHighlight(highlight)
    // At large font sizes, or in a narrow cell, trailing content squeezes the text to a sliver: it moves under the text instead.
    // Both widths come from the last layout and do not depend on where the trailing sits, so either one changing re-decides.
    var roomPx by remember { mutableIntStateOf(0) } // the text and the trailing together; 0 until measured
    var trailingPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val besidePx = roomPx - trailingPx - with(density) { SfSpacing.m.roundToPx() } // the text's width with the trailing beside it
    val titleStyle = MaterialTheme.typography.titleMedium
    val measurer = rememberTextMeasurer()
    val titlePx = remember(headline, titleStyle, density) { measurer.measure(headline, titleStyle, softWrap = false).size.width }
    val narrow = roomPx > 0 && trailingPx > 0 && with(density) {
        besidePx < MIN_TEXT_BESIDE_TRAILING.roundToPx() || (besidePx < TIGHT_TEXT_BESIDE_TRAILING.roundToPx() && titlePx > besidePx)
    }
    val trailingBelow = trailing != null && (density.fontScale > 1.5f || narrow)
    val measuredTrailing: @Composable () -> Unit = { Box(Modifier.onSizeChanged { trailingPx = it.width }) { trailing?.invoke() } }
    val row: @Composable () -> Unit = {
        Row(
            Modifier.fillMaxWidth().heightIn(min = if (onClick != null) maxOf(minHeight, SfSizes.minTouchTarget) else minHeight).padding(horizontal = SfSpacing.m, vertical = SfSpacing.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SfSpacing.m),
        ) {
            when {
                leadingImage != null || (leading == null && leadingText != null) -> {
                    // The real icon and its letter fallback are one size, so the row does not jump when the icon loads.
                    Box {
                        SfAppIcon(leadingImage, leadingText.orEmpty(), leadingImageSize)
                        if (leadingTone == SfCardTone.Warning) WarningBadge(leadingImageSize, Modifier.align(Alignment.BottomEnd))
                    }
                }
                leading != null -> {
                    val tile = if (leadingTone == SfCardTone.Warning) sfCardColors(leadingTone)
                    else if (leadingActive) colors.primaryContainer to colors.primary
                    else colors.surfaceContainerHigh to colors.onSurfaceVariant
                    Box(Modifier.defaultMinSize(SfSizes.iconTile, SfSizes.iconTile).background(tile.first, MaterialTheme.shapes.small), contentAlignment = Alignment.Center) {
                        SfIconImage(leading, null, Modifier.size(SfSizes.icon), tile.second)
                    }
                }
            }
            Row(
                Modifier.weight(1f).onSizeChanged { roomPx = it.width },
                horizontalArrangement = Arrangement.spacedBy(SfSpacing.m),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(headline, style = titleStyle)
                    // A changed line crosses over; the headline stays put.
                    SupportingLine(supporting, supportingIcon)
                    if (trailingBelow) Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { measuredTrailing() }
                }
                if (!trailingBelow && trailing != null) measuredTrailing()
            }
        }
    }
    val bumped = modifier.graphicsLayer { scaleX = hl.scale; scaleY = hl.scale }
    val container = lerp(colors.surfaceContainer, colors.primaryContainer, hl.tint)
    if (onClick != null) {
        Surface(onClick, bumped.semantics { role = Role.Button; onClick(onClickLabel, null) }, shape = MaterialTheme.shapes.large, color = container, contentColor = colors.onSurface, content = row)
    } else {
        Surface(bumped, shape = MaterialTheme.shapes.large, color = container, contentColor = colors.onSurface, content = row)
    }
}

/** The supporting line, with an optional decorative icon before it. The icon fades in and out with the line's presence only, so it stays put when the text changes. */
@Composable
private fun SupportingLine(supporting: String?, icon: (@Composable () -> Unit)?) {
    val style = MaterialTheme.typography.bodyMedium
    val text: @Composable () -> Unit = {
        SfCrossfade(supporting) { line -> if (line != null) Text(line, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    if (icon == null) return text()
    Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
        // The slot is one first line tall (it grows with the font), so the icon sits mid-line however the text wraps; a bigger icon overflows it, not squeezed.
        val lineHeight = with(LocalDensity.current) { style.lineHeight.toDp() }
        val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        AnimatedVisibility(supporting != null, enter = fadeIn(fade), exit = fadeOut(fade)) {
            Box(Modifier.height(lineHeight).wrapContentHeight(Alignment.CenterVertically, unbounded = true).clearAndSetSemantics {}) { icon() }
        }
        Box(Modifier.weight(1f)) { text() }
    }
}

/** A small amber "!" disc on an app icon's corner; sized from the icon so it reads at 40 and 56 dp. */
@Composable
private fun WarningBadge(iconSize: Dp, modifier: Modifier) {
    val (fill, ink) = sfCardColors(SfCardTone.Warning)
    val side = iconSize * BADGE
    Box(modifier.size(side).background(fill, CircleShape), contentAlignment = Alignment.Center) {
        SfIconImage(SfIcon.Alert, null, Modifier.size(side * BADGE_GLYPH), ink)
    }
}

/** Least width the headline and supporting line keep beside the trailing content (a 268 dp cell's "Offline ⋮" leaves 51 dp). */
private val MIN_TEXT_BESIDE_TRAILING = 80.dp

/**
 * Below this the trailing content also moves under a headline that would wrap beside it, and stays beside one that fits: a
 * 360 dp phone's Play leaves 96 dp ("Bluey" keeps it beside), a 393 dp phone's 113 dp (beside, the title wraps by words).
 */
private val TIGHT_TEXT_BESIDE_TRAILING = 108.dp

private const val BADGE = 0.4f
private const val BADGE_GLYPH = 0.7f
