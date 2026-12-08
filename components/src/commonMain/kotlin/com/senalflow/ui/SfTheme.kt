package com.senalflow.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import com.senalflow.ui.tokens.SfColors
import com.senalflow.ui.tokens.SfShapes
import com.senalflow.ui.tokens.SfTypography

/** Material 3 set up from the Sf tokens. Dark follows the system; dynamic color is never used. */
@Composable
public fun SfTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    motionScheme: MotionScheme = MotionScheme.standard(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) SfColors.dark else SfColors.light,
        motionScheme = motionScheme,
        shapes = SfShapes,
        typography = SfTypography,
        content = content,
    )
}
