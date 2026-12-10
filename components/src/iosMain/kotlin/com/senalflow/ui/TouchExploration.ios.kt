package com.senalflow.ui

import androidx.compose.runtime.Composable

// shortcut: VoiceOver is not read on iOS (compile-only target); read UIAccessibilityIsVoiceOverRunning when iOS ships.
@Composable
internal actual fun sfTouchExploration(): Boolean = false
