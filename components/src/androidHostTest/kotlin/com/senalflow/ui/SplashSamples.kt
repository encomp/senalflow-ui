package com.senalflow.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.senalflow.ui.tokens.SfColors

/** A neutral sample mark for tests and the showcase: a peak from the dot, on a 108 grid. No product's brand. */
internal fun sampleMark() = SfSplashMark(
    gridSize = 108f,
    route = Path().apply { moveTo(30f, 72f); lineTo(54f, 34f); lineTo(78f, 72f) },
    dotHome = Offset(30f, 72f),
    dotRadius = 5.2f,
    stroke = 7.4f,
    nodCenter = Offset(54f, 54f),
)

internal fun sampleStyle(handoff: SfSplashHandoff = SfSplashHandoff.FlyToTile(SfColors.light.primary, 26f)) = SfSplashStyle(
    background = SfColors.light.primary,
    dot = SfColors.light.tertiary,
    line = Color.White,
    name = "sample",
    mark = sampleMark(),
    handoff = handoff,
)

internal class FakeSplashMemory(private var played: Boolean = false) : SfSplashMemory {
    override fun fullPlayed() = played
    override fun markFullPlayed() { played = true }
}
