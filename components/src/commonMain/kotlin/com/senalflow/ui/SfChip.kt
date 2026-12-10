package com.senalflow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.senalflow.ui.tokens.SfSpacing

/**
 * A small status pill. [online] null shows no dot; true a filled dot on the primary container;
 * false a hollow dot on a grey pill. [live] false keeps the online dot still (a screen keeps one loop).
 */
@Composable
public fun SfChip(text: String, modifier: Modifier = Modifier, online: Boolean? = null, live: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    val off = online == false
    Surface(
        modifier,
        shape = CircleShape,
        color = if (off) colors.surfaceContainerHigh else colors.primaryContainer,
        contentColor = if (off) colors.onSurfaceVariant else colors.onPrimaryContainer,
    ) {
        Row(
            Modifier.padding(horizontal = SfSpacing.m - SfSpacing.xs, vertical = SfSpacing.xs + SfSpacing.xs / 2),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SfSpacing.s),
        ) {
            // The text says the state, so the dot is decorative.
            if (online != null) SfStatusDot(online, contentDescription = "", live = live && online)
            Text(text, style = MaterialTheme.typography.labelMedium)
        }
    }
}
