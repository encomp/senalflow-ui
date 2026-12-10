package com.senalflow.ui

import androidx.compose.ui.semantics.stateDescription
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.lerp
import com.senalflow.ui.tokens.SfMotion
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfSizes

/**
 * What a tablet badge says: the app is on that tablet, it is not, nobody has checked yet, the show is downloaded there
 * (filled), or the download needs a check (amber).
 */
public enum class SfBadgeKind { CanPlay, Missing, Unknown, Downloaded, Check }

private val SfBadgeKind.spoken: String
    get() = when (this) {
        SfBadgeKind.CanPlay -> "Can play"
        SfBadgeKind.Missing -> "App not installed"
        SfBadgeKind.Unknown -> "Needs internet"
        SfBadgeKind.Downloaded -> "Downloaded"
        SfBadgeKind.Check -> "Check download"
    }

/**
 * A tablet's first letter in a circle (Main board): [SfBadgeKind.CanPlay] is outlined in the primary color,
 * [SfBadgeKind.Missing] is dashed, [SfBadgeKind.Unknown] is a quiet solid outline, [SfBadgeKind.Downloaded] is filled
 * primary, [SfBadgeKind.Check] is amber. [contentDescription] says the
 * same in words, such as "Ethan: can play"; TalkBack also hears the kind as its state ("Can play", "Downloaded").
 */
@Composable
public fun SfTabletBadge(letter: String, kind: SfBadgeKind, contentDescription: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val warning = LocalSfWarning.current
    val stroke = SfSizes.border
    // st-fill: a badge that turns Downloaded fills in over ARRIVE_MILLIS and bumps; one that starts Downloaded is just filled.
    val fill = remember { Animatable(if (kind == SfBadgeKind.Downloaded) 1f else 0f) }
    val spec: AnimationSpec<Float> = if (LocalSfReducedMotion.current) snap() else tween(SfMotion.ARRIVE_MILLIS, easing = SfMotion.easing)
    LaunchedEffect(kind) { if (kind == SfBadgeKind.Downloaded) fill.animateTo(1f, spec) else fill.snapTo(0f) }
    val letterColor = when (kind) {
        SfBadgeKind.CanPlay -> colors.primary
        SfBadgeKind.Check -> warning.onContainer
        else -> colors.onSurfaceVariant
    }
    // The letter's color before the fill, so it does not jump from a color the badge never had.
    val before = remember { arrayOf(letterColor) }
    if (kind != SfBadgeKind.Downloaded) before[0] = letterColor
    val ring = when (kind) {
        SfBadgeKind.CanPlay -> Modifier.border(stroke, colors.primary, CircleShape)
        SfBadgeKind.Downloaded -> Modifier.border(stroke, colors.primary, CircleShape)
        SfBadgeKind.Check -> Modifier.border(stroke, warning.onContainer, CircleShape)
        SfBadgeKind.Unknown -> Modifier.border(stroke, colors.outlineVariant, CircleShape)
        SfBadgeKind.Missing -> Modifier.drawBehind {
            val w = stroke.toPx()
            val dash = 3.dp.toPx()
            drawCircle(
                colors.onSurfaceVariant,
                radius = (size.minDimension - w) / 2,
                style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
            )
        }
    }
    Box(
        modifier.sfBump(kind, enabled = kind == SfBadgeKind.Downloaded).size(SfSizes.tabletBadge)
            .then(
                when (kind) {
                    SfBadgeKind.Downloaded -> Modifier.drawBehind { drawCircle(colors.primary, alpha = fill.value) }
                    SfBadgeKind.Check -> Modifier.background(warning.container, CircleShape)
                    else -> Modifier
                },
            ).then(ring).clearAndSetSemantics {
                this.contentDescription = contentDescription
                stateDescription = kind.spoken
            },
        contentAlignment = Alignment.Center,
    ) {
        // Letter in dp whatever the font scale, so the letter always fits the 24 dp circle.
        val base = MaterialTheme.typography.labelSmall
        val (letterSize, lineHeight) = with(LocalDensity.current) { SfSizes.tabletBadgeLetter.toSp() to base.lineHeight.value.dp.toSp() }
        Text(
            letter,
            color = if (kind == SfBadgeKind.Downloaded) lerp(before[0], colors.onPrimary, fill.value) else letterColor,
            // Fixed size: the circle does not grow with the font setting.
            style = base.copy(fontSize = letterSize, lineHeight = lineHeight, fontWeight = FontWeight.ExtraBold),
        )
    }
}
