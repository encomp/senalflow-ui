package com.senalflow.ui

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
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

    /**
     * Moves input focus to the target marked with [key] at the next frame (one frame later again when the target is not
     * attached yet, e.g. a lazy item), then (when [reader] is true) the screen reader's focus. A key with no target on
     * screen does nothing. A second call before the first ran wins.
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
        // runCatching: the target can be gone (the screen left) by the time this runs, or not attached yet.
        var focused = runCatching { handoff.requester.requestFocus() }.getOrDefault(false)
        if (!focused) { // e.g. a heading in a lazy grid item, composed at the next layout
            withFrameNanos {}
            focused = runCatching { handoff.requester.requestFocus() }.getOrDefault(false)
        }
        if (focused && handoff.reader) {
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
    if (handoff.pending != key && !held) return this
    return focusRequester(handoff.requester).onFocusChanged { held = it.isFocused }.focusable()
}
