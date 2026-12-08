package com.senalflow.ui

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable

public enum class SfWidth { Compact, Medium, Expanded }

/** Material's width classes: under 600 dp Compact, under 840 dp Medium, else Expanded. */
public fun sfWidthFor(widthDp: Int): SfWidth = when {
    widthDp < 600 -> SfWidth.Compact
    widthDp < 840 -> SfWidth.Medium
    else -> SfWidth.Expanded
}

/** The current window's width class, so screens never import Material to pick a layout. */
@Composable
public fun sfWidth(): SfWidth = sfWidthFor(currentWindowAdaptiveInfoV2().windowSizeClass.minWidthDp)
