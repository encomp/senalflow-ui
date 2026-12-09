package com.senalflow.ui

import androidx.compose.animation.Crossfade
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Fades from the old [content] to the new one when [targetState] changes, with the theme's state-change motion; under
 * reduced motion ([SfTheme]) it swaps at once. Use it instead of a raw tween.
 */
@Composable
public fun <T> SfCrossfade(targetState: T, modifier: Modifier = Modifier, content: @Composable (T) -> Unit) {
    Crossfade(targetState, modifier, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "SfCrossfade", content = content)
}
