package com.senalflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import com.senalflow.ui.tokens.SfSpacing

/**
 * A card panel (link card, banner, steps); children are stacked with small gaps. It does not clip, so a burst or a pop
 * inside may draw past its edge, as on the boards.
 */
@Composable
public fun SfCard(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    val color = MaterialTheme.colorScheme.surfaceContainer
    CompositionLocalProvider(LocalContentColor provides contentColorFor(color)) {
        Column(
            modifier.semantics { isTraversalGroup = true }.background(color, MaterialTheme.shapes.large).padding(SfSpacing.m),
            verticalArrangement = Arrangement.spacedBy(SfSpacing.s),
            horizontalAlignment = horizontalAlignment,
            content = content,
        )
    }
}
