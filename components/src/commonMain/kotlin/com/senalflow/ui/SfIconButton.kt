package com.senalflow.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.senalflow.ui.tokens.SfSizes

/** A primary-colored icon on a touch target, such as the settings gear. */
@Composable
public fun SfIconButton(icon: SfIcon, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick, modifier.size(SfSizes.minTouchTarget)) {
        SfIconImage(icon, contentDescription, Modifier.size(SfSizes.icon), MaterialTheme.colorScheme.primary)
    }
}
