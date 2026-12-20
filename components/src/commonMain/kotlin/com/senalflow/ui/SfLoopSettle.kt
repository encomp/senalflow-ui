package com.senalflow.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.IntState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import com.senalflow.ui.tokens.SfMotion
import kotlinx.coroutines.delay

/** Touches anywhere in the [SfScreen] around a loop; a settled steady loop plays again on the next one. */
internal val LocalSfTouches = staticCompositionLocalOf<IntState> { mutableIntStateOf(0) }

/** Counts each touch in the Initial pass without consuming it, so it never steals a tap from what is under it. */
internal fun Modifier.countTouches(touches: MutableIntState): Modifier = pointerInput(touches) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        touches.intValue++
    }
}

/**
 * [running] for a steady state such as playing or linked (#105): true for [SfMotion.SETTLE_MILLIS], then false until a
 * touch in its screen, a change of [running] (a new state, back on screen) or a new composition (back from the back stack).
 * Waiting and problem loops never settle: 07-motion says a waiting state never looks frozen.
 */
@Composable
internal fun steady(running: Boolean): Boolean {
    val touches = LocalSfTouches.current.intValue
    var settled by remember { mutableStateOf(false) }
    LaunchedEffect(running, touches) {
        settled = false
        if (running) {
            delay(SfMotion.SETTLE_MILLIS.toLong())
            settled = true
        }
    }
    return running && !settled
}
