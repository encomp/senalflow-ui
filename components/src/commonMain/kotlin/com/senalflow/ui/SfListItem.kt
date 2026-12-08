package com.senalflow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/** A card row: headline, optional supporting line, optional trailing content. Tappable when [onClick] is set. */
@Composable
public fun SfListItem(
    headline: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val row: @Composable () -> Unit = {
        Row(
            Modifier.fillMaxWidth().heightIn(min = SfSizes.listItemMinHeight).padding(horizontal = SfSpacing.m, vertical = SfSpacing.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SfSpacing.m),
        ) {
            Column(Modifier.weight(1f)) {
                Text(headline, style = MaterialTheme.typography.titleMedium)
                if (supporting != null) {
                    Text(
                        supporting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            trailing?.invoke()
        }
    }
    val colors = MaterialTheme.colorScheme
    if (onClick != null) {
        Surface(onClick, modifier, shape = MaterialTheme.shapes.large, color = colors.surfaceContainer, content = row)
    } else {
        Surface(modifier, shape = MaterialTheme.shapes.large, color = colors.surfaceContainer, content = row)
    }
}
