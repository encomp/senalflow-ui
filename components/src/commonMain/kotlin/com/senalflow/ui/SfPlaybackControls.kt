package com.senalflow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/** The labels and actions of a [SfPlaybackCard]'s three buttons. */
internal class PlaybackButtons(
    val playLabel: String,
    val backLabel: String,
    val forwardLabel: String,
    val onTogglePlay: () -> Unit,
    val onSkipBack: () -> Unit,
    val onSkipForward: () -> Unit,
)

/**
 * The card's progress line and its back 10 / play / forward 10 row (CardsSkips board). Only the play button may loop,
 * while [waiting]; [bump] is its scale, read only in its layer, held by the card so a retry's controls bump too.
 */
@Composable
internal fun PlaybackControls(
    playing: Boolean,
    progress: () -> Float,
    positionText: String,
    durationText: String?,
    waiting: Boolean,
    bump: () -> Float,
    skips: Boolean,
    buttons: PlaybackButtons,
) = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    // The times tick every second; inside the card's live region they would be read out each time, so they stay visual.
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SfSpacing.s),
    ) {
        SfText(positionText, style = SfTextStyle.Caption, tone = SfTextTone.Muted)
        LinearProgressIndicator(
            progress,
            Modifier.weight(1f),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.outlineVariant, // still seen on the teal and amber tones
            strokeCap = StrokeCap.Round,
            gapSize = Dp.Hairline,
            drawStopIndicator = {},
        )
        if (durationText != null) SfText(durationText, style = SfTextStyle.Caption, tone = SfTextTone.Muted)
    }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SfSizes.placeholderGap, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val skip = Modifier.size(SfSizes.minTouchTarget)
        SfSkipButton(SfSkipDirection.Back, buttons.onSkipBack, buttons.backLabel, skip, enabled = skips)
        SfCompactPlayButton(
            playing, buttons.onTogglePlay, buttons.playLabel,
            Modifier.graphicsLayer {
                scaleX = bump()
                scaleY = bump()
            }.size(SfSizes.cardPlay),
            still = !waiting,
        )
        SfSkipButton(SfSkipDirection.Forward, buttons.onSkipForward, buttons.forwardLabel, skip, enabled = skips)
    }
}
