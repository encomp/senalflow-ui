package com.senalflow.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.MotionDurationScale

/**
 * shortcut: iOS has no MotionDurationScale here, so its Reduce Motion is not read; read
 * UIAccessibilityIsReduceMotionEnabled when the iOS app ships.
 */
@Composable
internal actual fun systemReducedMotion(): Boolean =
    rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor == 0f
