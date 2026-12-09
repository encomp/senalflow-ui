package com.senalflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.senalflow.ui.tokens.SfSizes

/**
 * Where the skip and play buttons sit while they cannot be used (RemoteStates offline frame): three plain circles,
 * faded, not tappable and hidden from accessibility. Say why in text next to it.
 */
@Composable
public fun SfControlsPlaceholder(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.alpha(DISABLED_ALPHA).clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(SfSizes.placeholderGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(SfSizes.skipButton).background(colors.surfaceContainer, CircleShape))
        Box(Modifier.size(SfSizes.placeholderPlay).background(colors.outline, CircleShape))
        Box(Modifier.size(SfSizes.skipButton).background(colors.surfaceContainer, CircleShape))
    }
}
