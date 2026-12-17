package com.senalflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.platform.LocalDensity
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * A card row: optional [leading] icon on a tile (teal when [leadingActive], grey otherwise), headline,
 * optional supporting line (crossfading when it changes), optional trailing content (under the text above 150 % font). Tappable when [onClick] is set.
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
) {
    // At large font sizes trailing content squeezes the text to a sliver: it moves under the text instead.
    val trailingBelow = trailing != null && LocalDensity.current.fontScale > 1.5f
    val row: @Composable () -> Unit = {
        Row(
            Modifier.fillMaxWidth().heightIn(min = if (onClick != null) maxOf(SfSizes.listItemMinHeight, SfSizes.minTouchTarget) else SfSizes.listItemMinHeight).padding(horizontal = SfSpacing.m, vertical = SfSpacing.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SfSpacing.m),
        ) {
            if (leading != null) {
                val c = MaterialTheme.colorScheme
                Box(
                    Modifier.size(SfSizes.iconTile).background(if (leadingActive) c.primaryContainer else c.surfaceContainerHigh, MaterialTheme.shapes.small),
                    contentAlignment = Alignment.Center,
                ) {
                    SfIconImage(leading, null, Modifier.size(SfSizes.icon), if (leadingActive) c.primary else c.onSurfaceVariant)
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
    val colors = MaterialTheme.colorScheme
    if (onClick != null) {
        Surface(onClick, modifier, shape = MaterialTheme.shapes.large, color = colors.surfaceContainer, content = row)
    } else {
        Surface(modifier, shape = MaterialTheme.shapes.large, color = colors.surfaceContainer, content = row)
    }
}
