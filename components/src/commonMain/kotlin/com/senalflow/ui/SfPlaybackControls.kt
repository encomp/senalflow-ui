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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.DpSize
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
 * while [waiting]; [timeline] false leaves out the times and the line. [bump] is its scale, read only in its layer, held by the card so a retry's controls bump too.
 */
@Composable
internal fun PlaybackControls(
    playing: Boolean,
    progress: () -> Float,
    positionText: () -> String,
    durationText: String?,
    waiting: Boolean,
    bump: () -> Float,
    skips: Boolean,
    buttons: PlaybackButtons,
    timeline: Boolean = true,
) = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    // The times tick every second; inside the card's live region they would be read out each time, so they stay visual.
    // The position is only drawn, in a box sized once, so a tick changes no layout and TalkBack gets no event.
    if (timeline) Row(
        Modifier.fillMaxWidth().clearAndSetSemantics {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SfSpacing.s),
    ) {
        DrawnTime(positionText, widest = durationText ?: UNKNOWN_DURATION_WIDEST, alignEnd = true)
        LinearProgressIndicator(
            progress,
            Modifier.weight(1f),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.outlineVariant, // still seen on the teal and amber tones
            strokeCap = StrokeCap.Round,
            gapSize = Dp.Hairline,
            drawStopIndicator = {},
        )
        if (durationText != null) DrawnTime({ durationText }, widest = durationText, alignEnd = false)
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

/** Longest position when the duration is unknown: hours, as formatted by the app. */
private const val UNKNOWN_DURATION_WIDEST = "0:00:00"

/**
 * A muted caption time, [text] read only while drawing, in a box as wide as [widest] with tabular digits, so a new
 * time redraws without a layout pass. [alignEnd] puts a shorter time against the progress line.
 */
@Composable
private fun DrawnTime(text: () -> String, widest: String, alignEnd: Boolean) {
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.bodyMedium.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontFeatureSettings = "tnum",
    )
    val box = remember(measurer, style, widest) {
        measurer.measure(widest.replace(Regex("[0-9]"), "0"), style).size
    }
    val boxDp = with(LocalDensity.current) { DpSize(box.width.toDp(), box.height.toDp()) }
    Spacer(
        Modifier.size(boxDp).drawBehind {
            val laid = measurer.measure(text(), style)
            drawText(laid, topLeft = Offset(if (alignEnd) size.width - laid.size.width else 0f, 0f))
        },
    )
}
