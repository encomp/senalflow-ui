package com.senalflow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
 */
public class SfNavItem(public val label: String, public val icon: SfIcon, public val badge: Int? = null)

/**
 * The main navigation (Main and ShowsWide boards): a bottom bar when [rail] is false, a 96 dp column at the start
 * edge when true. [selected] is the index of the current item; its icon sits on a pill that crossfades in and its
 * label turns bold. Each item is a tab in one selectable group for TalkBack ("tab 1 of 2").
 * The bar pads only the system insets on the sides it touches (navigation bar at the bottom; the rail pads the system
 * bars and any display cutout at the start edge and the top and bottom), so the caller must not pad those again: beside
 * the rail, consume [SfNavBarRailInsets].
 */
@Composable
public fun SfNavBar(items: List<SfNavItem>, selected: Int, onSelect: (Int) -> Unit, rail: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier, color = colors.surfaceContainer) {
        if (rail) {
            Column(
                Modifier
                    .fillMaxHeight()
                    // Outside the width, so the items keep their 96 dp beside a bar or cutout.
                    .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
                    .width(SfSizes.navRailWidth)
                    .padding(top = SfSpacing.l)
                    .selectableGroup(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(SfSizes.navRailGap),
            ) {
                items.forEachIndexed { i, item -> NavItem(item, i == selected, { onSelect(i) }, Modifier.fillMaxWidth()) }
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

@Composable
private fun NavItem(item: SfNavItem, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val spec = if (LocalSfReducedMotion.current) snap() else tween<Float>(SfMotion.STATE_CHANGE_MILLIS, easing = SfMotion.easing)
    val pill by animateFloatAsState(if (selected) 1f else 0f, spec, label = "pill")
    Column(
        modifier
            .heightIn(min = SfSizes.navItemMinHeight)
            .selectable(selected, onClick = onClick, role = Role.Tab)
            .semantics { if (item.badge != null) contentDescription = "${item.label}, ${badgeText(item.badge)}" }
            .padding(top = SfSizes.navItemTopPad),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SfSpacing.xs),
    ) {
        val tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant
        Box(
            Modifier.size(SfSizes.navPillWidth, SfSizes.navPillHeight).drawBehind {
                drawRoundRect(colors.primaryContainer, cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2), alpha = pill)
            },
            contentAlignment = Alignment.Center,
        ) {
            // A count that rose since the last composition; falling or first showing does not bump.
            val last = remember { intArrayOf(item.badge ?: 0) }
            val rose = (item.badge ?: 0) > last[0]
            SideEffect { last[0] = item.badge ?: 0 }
            Box(Modifier.size(SfSizes.icon).sfBump(item.badge, rose)) {
                SfIconImage(item.icon, null, Modifier.size(SfSizes.icon), tint)
                if (item.badge != null) NavBadge(item.badge, Modifier.align(Alignment.TopEnd).offset(SfSizes.navBadgeOutX, -SfSizes.navBadgeOutY))
            }
        }
        Text(
            item.label,
            Modifier.clearBadgeSemantics(item.badge != null),
            color = tint,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
        )
    }
}

// The tab's description carries the label and the count, so neither is read a second time.
private fun Modifier.clearBadgeSemantics(has: Boolean) = if (has) clearAndSetSemantics {} else this

private fun badgeText(count: Int) = if (count > 99) "99+" else count.toString()

@Composable
private fun NavBadge(count: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .defaultMinSize(SfSizes.navBadgeMin, SfSizes.navBadgeMin)
            .background(colors.primary, CircleShape)
            .padding(horizontal = SfSpacing.xs)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) { Text(badgeText(count), color = colors.onPrimary, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)) }
}
