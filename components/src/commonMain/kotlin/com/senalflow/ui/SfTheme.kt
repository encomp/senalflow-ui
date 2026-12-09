package com.senalflow.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.senalflow.ui.tokens.SfColors
import com.senalflow.ui.tokens.SfShapes
import com.senalflow.ui.tokens.SfTypography

/**
 * Material 3 set up from the Sf tokens. Dark follows the system; dynamic color is never used.
 * [reducedMotion] (default: the system's remove-animations setting, or an outer SfTheme's value) stops every Sf loop
 * and turns [motionScheme] into jumps; this is the only place it is decided.
 */
@Composable
public fun SfTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    motionScheme: MotionScheme = MotionScheme.standard(),
    reducedMotion: Boolean = LocalSfReducedMotion.current || systemReducedMotion(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) SfColors.dark else SfColors.light,
        motionScheme = if (reducedMotion) InstantMotionScheme else motionScheme,
        shapes = SfShapes,
        typography = SfTypography,
    ) {
        CompositionLocalProvider(LocalSfReducedMotion provides reducedMotion, content = content)
    }
}
