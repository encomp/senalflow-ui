package com.senalflow.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.TextAutoSize
import kotlin.math.floor
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * What the rail pads at the start edge: the system bars and a display cutout (a landscape phone gets the rail, and its
 * cutout may sit on that side). Content beside the rail consumes these, so SfScreen does not pad them again.
 */
public val SfNavBarRailInsets: WindowInsets
    @Composable get() = WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Start)

/**
 * One destination of an [SfNavBar]: its [label] and [icon]. A [badge] count draws a pill at the icon's top end ("99+"
 * above 99) and the tab reads "label, count"; when the count rises, the icon and pill bump.
 * A [progress] in 0..1 draws a 2 dp ring around the icon (J30, Trip tab) that fills over
 * [SfMotion.STATE_CHANGE_LONG_MILLIS] per step; when it reaches 1 the icon bumps once. [stateDescription] is what
 * TalkBack says about the tab's state, such as "2 of 3 tablets ready".
 */
public class SfNavItem(
    public val label: String,
    public val icon: SfIcon,
    public val badge: Int? = null,
    public val progress: Float? = null,
    public val stateDescription: String? = null,
)

/**
 * The main navigation (Main and ShowsWide boards): a bottom bar when [rail] is false, a 96 dp column at the start
 * edge when true. [selected] is the index of the current item; its icon sits on a pill and its label turns bold. On
 * the bar the pill crossfades in; on the rail one pill glides between items over [SfMotion.STATE_CHANGE_MILLIS] (J28).
 * Each item is a tab in one selectable group for TalkBack ("tab 1 of 2").
 * The bar pads only the system insets on the sides it touches (navigation bar at the bottom; the rail pads the system
 * bars and any display cutout at the start edge and the top and bottom), so the caller must not pad those again: beside
 * the rail, consume [SfNavBarRailInsets].
 */
@Composable
public fun SfNavBar(items: List<SfNavItem>, selected: Int, onSelect: (Int) -> Unit, rail: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier, color = colors.surfaceContainer) {
        if (rail) {
            // One pill behind the column, gliding from item to item; at rest it sits where each item's own pill would.
            val reduced = LocalSfReducedMotion.current
            val at = remember { Animatable(selected.toFloat()) }
            LaunchedEffect(selected, reduced) {
                if (reduced) at.snapTo(selected.toFloat()) else at.animateTo(selected.toFloat(), tween(SfMotion.STATE_CHANGE_MILLIS, easing = SfMotion.easing))
            }
            val pills = remember { mutableStateMapOf<Int, Rect>() }
            var origin by remember { mutableStateOf(Offset.Zero) }
            Column(
                Modifier
                    .onPlaced { origin = it.positionInRoot() }
                    .drawBehind {
                        if (selected !in items.indices) return@drawBehind
                        val f = at.value.coerceIn(0f, items.lastIndex.toFloat())
                        val i = floor(f).toInt()
                        val from = pills[i] ?: return@drawBehind
                        val to = pills[minOf(i + 1, items.lastIndex)] ?: from
                        // The pill's own laid-out size, so at rest it draws exactly as the item's own pill would.
                        drawRoundRect(colors.primaryContainer, lerp(from.topLeft, to.topLeft, f - i) - origin, from.size, CornerRadius(from.height / 2))
                    }
                    .fillMaxHeight()
                    // Outside the width, so the items keep their 96 dp beside a bar or cutout.
                    .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
                    .width(SfSizes.navRailWidth)
                    .padding(top = SfSpacing.l)
                    .selectableGroup(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(SfSizes.navRailGap),
            ) {
                items.forEachIndexed { i, item -> NavItem(item, i == selected, { onSelect(i) }, Modifier.fillMaxWidth(), onPill = { pills[i] = it }) }
            }
        } else {
            Row(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                    .padding(horizontal = SfSpacing.s)
                    .selectableGroup(),
            ) {
                items.forEachIndexed { i, item -> NavItem(item, i == selected, { onSelect(i) }, Modifier.weight(1f)) }
            }
        }
    }
}

/** One item; [onPill] (the rail) takes the pill's place in the root and draws the pill itself, else the item crossfades its own. */
@Composable
private fun NavItem(item: SfNavItem, selected: Boolean, onClick: () -> Unit, modifier: Modifier, onPill: ((Rect) -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    val reduced = LocalSfReducedMotion.current
    val spec = if (reduced) snap() else tween<Float>(SfMotion.STATE_CHANGE_MILLIS, easing = SfMotion.easing)
    val pill by animateFloatAsState(if (selected) 1f else 0f, spec, label = "pill")
    val ringSpec = if (reduced) snap() else tween<Float>(SfMotion.STATE_CHANGE_LONG_MILLIS, easing = SfMotion.easing)
    val ring by animateFloatAsState(item.progress?.coerceIn(0f, 1f) ?: 0f, ringSpec, label = "ring")
    val full = (item.progress ?: 0f) >= 1f
    Column(
        modifier
            .heightIn(min = SfSizes.navItemMinHeight)
            .selectable(selected, onClick = onClick, role = Role.Tab)
            .semantics {
                if (item.badge != null) contentDescription = "${item.label}, ${badgeText(item.badge)}"
                if (item.stateDescription != null) stateDescription = item.stateDescription
            }
            .padding(top = SfSizes.navItemTopPad),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SfSpacing.xs),
    ) {
        val tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant
        Box(
            Modifier.size(SfSizes.navPillWidth, SfSizes.navPillHeight)
                .then(if (onPill != null) Modifier.onPlaced { onPill(Rect(it.positionInRoot(), it.size.toSize())) } else Modifier)
                .drawBehind {
                    if (onPill == null) drawRoundRect(colors.primaryContainer, cornerRadius = CornerRadius(size.height / 2), alpha = pill)
                    if (item.progress != null) {
                        // Motion picks board: a ring of radius 17 around the icon, the track under a primary arc from 12 o'clock.
                        val stroke = Stroke(SfSizes.border.toPx(), cap = StrokeCap.Round)
                        val r = NAV_RING_RADIUS.toPx()
                        drawCircle(colors.primaryContainer, r, style = stroke)
                        if (ring > 0f) drawArc(colors.primary, -90f, 360f * ring, false, center - Offset(r, r), Size(r * 2, r * 2), style = stroke)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            // A count that rose since the last composition; falling or first showing does not bump.
            val last = remember { intArrayOf(item.badge ?: 0) }
            val rose = (item.badge ?: 0) > last[0]
            SideEffect { last[0] = item.badge ?: 0 }
            Box(Modifier.size(SfSizes.icon).testTag(NAV_ICON_TAG).sfBump(item.badge, rose).sfBump(full, full)) {
                SfIconImage(item.icon, null, Modifier.size(SfSizes.icon), tint)
                if (item.badge != null) NavBadge(item.badge, Modifier.align(Alignment.TopStart).growingAwayFromIcon(scaled = LocalDensity.current.fontScale > 1f))
            }
        }
        Text(
            item.label,
            // A little inset, so at large font scales neighbouring labels and the screen edges never touch (#82).
            Modifier.padding(horizontal = SfSpacing.xs).testTag(NAV_LABEL_TAG).clearBadgeSemantics(item.badge != null),
            color = tint,
            // One line, shrunk to fit the item (#82): never below 8 sp, nor below the 100 % label size once text is scaled up
            // (6 sp at 200 %), so a long label like "Settings" never breaks inside a word or runs past its slot.
            softWrap = false,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = minOf(8f, 12f / LocalDensity.current.fontScale).sp, maxFontSize = MaterialTheme.typography.labelMedium.fontSize),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
        )
    }
}

// The tab's description carries the label and the count, so neither is read a second time.
private fun Modifier.clearBadgeSemantics(has: Boolean) = if (has) clearAndSetSemantics {} else this

private val NAV_RING_RADIUS = 17.dp

// Test tags for the large-font layout checks (encomp/showtrip#82).
internal const val NAV_ICON_TAG = "sfNavIcon"
internal const val NAV_BADGE_TAG = "sfNavBadge"
internal const val NAV_LABEL_TAG = "sfNavLabel"

/**
 * Where the count starts: at 100 % text, [SfSizes.navBadgeOutX] short of a one-digit pill's far edge, tucked over the
 * icon's corner as on the board; with [scaled] text the taller pill would reach down over the glyph, so it starts at the
 * icon's edge. Either way a wider pill (two digits, "99+") grows to the end and down, away from the icon (#82).
 * offset and the alignment mirror in right-to-left layouts.
 */
private fun Modifier.growingAwayFromIcon(scaled: Boolean) =
    offset(if (scaled) SfSizes.icon else SfSizes.icon + SfSizes.navBadgeOutX - SfSizes.navBadgeMin, -SfSizes.navBadgeOutY)
        .wrapContentSize(Alignment.TopStart, unbounded = true)

private fun badgeText(count: Int) = if (count > 99) "99+" else count.toString()

@Composable
private fun NavBadge(count: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .testTag(NAV_BADGE_TAG) // the whole pill, its padding included
            .defaultMinSize(SfSizes.navBadgeMin, SfSizes.navBadgeMin)
            .background(colors.primary, CircleShape)
            .padding(horizontal = SfSpacing.xs)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) { Text(badgeText(count), color = colors.onPrimary, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)) }
}
