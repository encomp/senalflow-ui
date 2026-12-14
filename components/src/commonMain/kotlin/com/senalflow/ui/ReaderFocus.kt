package com.senalflow.ui

import androidx.compose.runtime.Composable

/** Moves the screen reader's focus to the node that holds input focus; does nothing while no screen reader runs. */
@Composable
internal expect fun rememberReaderFocus(): () -> Unit
