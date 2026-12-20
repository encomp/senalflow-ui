package com.senalflow.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/**
 * Full-bleed background; content sits inside the system bars, cutouts and keyboard.
 * This is the one place insets are handled, so screens add none of their own. It also counts touches, so steady loops
 * that settled play again ([steady]).
 */
@Composable
public fun SfScreen(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val touches = remember { mutableIntStateOf(0) }
    Surface(modifier.fillMaxSize().countTouches(touches), color = MaterialTheme.colorScheme.background) {
        CompositionLocalProvider(LocalSfTouches provides touches) {
            Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) { content() }
        }
    }
}
