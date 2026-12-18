package com.senalflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.senalflow.ui.tokens.SfSizes

/** A full-width 1 dp horizontal hairline in the theme's outline colour. Decorative: it has no semantics. */
@Composable
public fun SfDivider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(SfSizes.divider).background(MaterialTheme.colorScheme.outlineVariant))
}
