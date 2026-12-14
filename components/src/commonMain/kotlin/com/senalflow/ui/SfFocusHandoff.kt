package com.senalflow.ui

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged

/**
 * Moves the focus to a keyed target after something leaves the screen (a removed row, a tab switch): input focus, then the
 * screen reader's. Mark targets with [sfFocusHandoff]; get one from [rememberSfFocusHandoff].
 */
@Stable
public class SfFocusHandoff internal constructor() {
    internal val requester = FocusRequester()
    internal var pending: Any? by mutableStateOf(null)
    internal var reader = true

    /** Keys with a target on screen now; plain set, read only by the handoff's effect. */
    internal val targets = mutableSetOf<Any>()

    /**
     * Moves input focus to the target marked with [key] at the next frame, then (when [reader] is true) the screen
     * reader's focus. A key with no target on screen does nothing. A second call before the first ran wins.
     */
    public fun moveTo(key: Any, reader: Boolean = true) {
        this.reader = reader
        pending = key
    }
}

/** A [SfFocusHandoff] for this screen. */
@Composable
public fun rememberSfFocusHandoff(): SfFocusHandoff {
    val handoff = remember { SfFocusHandoff() }
    val readerFocus = rememberReaderFocus()
    val key = handoff.pending
    LaunchedEffect(key) {
        if (key == null) return@LaunchedEffect
        if (key !in handoff.targets) withFrameNanos {} // e.g. a heading in a lazy grid item, composed at the next layout
        // runCatching: the target can be gone (the screen left) by the time this runs.
        if (runCatching { handoff.requester.requestFocus() }.getOrDefault(false) && handoff.reader) {
            withFrameNanos {} // the focus is in the semantics tree from the next frame
            readerFocus()
        }
        if (handoff.pending == key) handoff.pending = null // a moveTo that landed meanwhile keeps its key
    }
    return handoff
}

/**
 * Marks a focus target for [handoff] under [key]. Focusable only while it is the pending target or still holds that
 * focus, so touch mode (the screen reader's) can focus it too, and it adds no stray focus stop the rest of the time.
 */
@Composable
public fun Modifier.sfFocusHandoff(handoff: SfFocusHandoff, key: Any): Modifier {
    var held by remember { mutableStateOf(false) }
    DisposableEffect(handoff, key) {
        handoff.targets += key
        onDispose { handoff.targets -= key }
    }
    return if (handoff.pending == key || held) focusRequester(handoff.requester).onFocusChanged { held = it.isFocused }.focusable() else this
}
