package com.senalflow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.senalflow.ui.tokens.SfSpacing

/** A card panel (link card, banner, steps); children are stacked with small gaps. */
@Composable
public fun SfCard(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier, shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(
            Modifier.padding(SfSpacing.m),
            verticalArrangement = Arrangement.spacedBy(SfSpacing.s),
            horizontalAlignment = horizontalAlignment,
            content = content,
        )
    }
}
