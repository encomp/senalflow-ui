package com.senalflow.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.senalflow.ui.tokens.SfColors
import com.senalflow.ui.tokens.SfShapes
import com.senalflow.ui.tokens.SfTypography

/** The theme's needs-attention colors (light or dark), set by [SfTheme]. */
internal val LocalSfWarning = staticCompositionLocalOf { SfColors.warningLight }

/**
 * Material 3 set up from the Sf tokens. Dark follows the system; dynamic color is never used.
 * [reducedMotion] (default: the system's remove-animations setting, or an outer SfTheme's value) stops every Sf loop
 * and turns [motionScheme] into jumps; this is the only place it is decided.
 * Every press ripple is the theme's teal (primary), light and dark; only controls filled with a colour of their own keep a
 * ripple of their content colour ([SfContentRipple]).
 */
@Composable
public fun SfTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    motionScheme: MotionScheme = MotionScheme.standard(),
    reducedMotion: Boolean = LocalSfReducedMotion.current || systemReducedMotion(),
    content: @Composable () -> Unit,
) {
    val scheme = if (darkTheme) SfColors.dark else SfColors.light
    MaterialTheme(
        colorScheme = scheme,
        motionScheme = if (reducedMotion) InstantMotionScheme else motionScheme,
        shapes = SfShapes,
        typography = SfTypography,
    ) {
        CompositionLocalProvider(
            LocalSfReducedMotion provides reducedMotion,
            LocalSfWarning provides if (darkTheme) SfColors.warningDark else SfColors.warningLight,
            LocalRippleConfiguration provides RippleConfiguration(color = scheme.primary),
            content = content,
        )
    }
}

/** A ripple of the content colour, for a control filled with a colour of its own (a teal ripple would vanish on teal). */
@Composable
internal fun SfContentRipple(content: @Composable () -> Unit): Unit =
    CompositionLocalProvider(LocalRippleConfiguration provides RippleConfiguration(), content = content)
