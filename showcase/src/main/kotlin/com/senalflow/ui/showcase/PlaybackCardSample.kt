package com.senalflow.ui.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.senalflow.ui.SfPlaybackCard
import com.senalflow.ui.SfPlaybackState
import com.senalflow.ui.tokens.SfSpacing

private val STATES = listOf(
    SfPlaybackState.Ready,
    SfPlaybackState.Waiting("pausing…"),
    SfPlaybackState.Confirmed("paused"),
    SfPlaybackState.Problem("Out of reach", "Check that it's on and nearby.", "Try again"),
)

/** The playback card in each state; play/pause (or Try again) moves the first card to its next state. */
@Composable
internal fun PlaybackCardSample() = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
    var step by remember { mutableIntStateOf(0) }
    Card(STATES[step % STATES.size], onNext = { step++ })
    for (state in STATES.drop(1)) Card(state)
    Card(SfPlaybackState.Ready, group = listOf("E", "N"))
}

@Composable
private fun Card(state: SfPlaybackState, group: List<String> = emptyList(), onNext: () -> Unit = {}) {
    val playing = state is SfPlaybackState.Ready || state is SfPlaybackState.Waiting
    SfPlaybackCard(
        name = if (group.isEmpty()) "Nate's tablet" else "Ethan + Nate · Started together",
        show = "The Sea Explorers",
        service = "Video app",
        playing = playing,
        progress = { 0.16f },
        positionText = { "3:40" },
        durationText = "23:00",
        state = state,
        stateLabel = when (state) {
            is SfPlaybackState.Problem -> state.title
            is SfPlaybackState.Waiting -> "Pausing"
            else -> if (playing) "Playing" else "Paused"
        },
        playLabel = "${if (playing) "Pause" else "Play"} The Sea Explorers",
        backLabel = "Back 10 seconds",
        forwardLabel = "Forward 10 seconds",
        onTogglePlay = onNext,
        onSkipBack = {},
        onSkipForward = {},
        onOpen = {},
        onTryAgain = onNext,
        modifier = Modifier.fillMaxWidth(),
        skips = group.isEmpty(),
        group = group,
    )
}
