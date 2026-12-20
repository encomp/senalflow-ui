package com.senalflow.ui

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** The CardsSkips/CardsStates board card in one [state], for the playback card's tests and shots. */
@Composable
internal fun PlaybackSample(
    state: SfPlaybackState = SfPlaybackState.Ready,
    playing: Boolean = true,
    skips: Boolean = true,
    group: List<String> = emptyList(),
    onTryAgain: () -> Unit = {},
    announceNow: Boolean = false,
    badge: String? = null,
    appIcon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier.width(360.dp),
    position: () -> String = { "3:40" },
    timeline: Boolean = true,
) = SfPlaybackCard(
    name = if (group.isEmpty()) "Nate's tablet" else "Ethan + Nate · Started together",
    show = "The Sea Explorers",
    service = "Video app",
    playing = playing,
    progress = { 0.16f },
    positionText = position,
    durationText = "23:00",
    state = state,
    stateLabel = when (state) {
        is SfPlaybackState.Problem -> "Out of reach"
        is SfPlaybackState.Waiting -> "Pausing"
        else -> if (playing) "Playing" else "Paused"
    },
    playLabel = "${if (playing) "Pause" else "Play"} The Sea Explorers on Nate's tablet",
    backLabel = "Back 10 seconds",
    forwardLabel = "Forward 10 seconds",
    onTogglePlay = {},
    onSkipBack = {},
    onSkipForward = {},
    onOpen = {},
    onTryAgain = onTryAgain,
    modifier = modifier,
    skips = skips,
    group = group,
    announceNow = announceNow,
    badge = badge,
    appIcon = appIcon,
    timeline = timeline,
)

internal val PAUSING = SfPlaybackState.Waiting("pausing…")
internal val PAUSED = SfPlaybackState.Confirmed("paused")
internal val OUT_OF_REACH = SfPlaybackState.Problem("Out of reach", "Check that it's on and nearby.", "Try again")
