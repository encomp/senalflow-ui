package com.senalflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/** What a [SfPlaybackCard] shows besides the show itself: nothing, a wait, a confirmed change, or a problem. */
public sealed interface SfPlaybackState {
    /** Plain controls. */
    public data object Ready : SfPlaybackState

    /** The tablet has not answered yet; [line] says what the card waits for, such as "pausing…". */
    public data class Waiting(public val line: String) : SfPlaybackState

    /** The tablet answered; [line] says so, such as "paused". The card tints teal and its button bumps once. */
    public data class Confirmed(public val line: String) : SfPlaybackState

    /** The tablet could not be reached: amber, [title], [reason] and one way out, [action]; the controls hide. */
    public data class Problem(public val title: String, public val reason: String, public val action: String) : SfPlaybackState
}

/**
 * One playing tablet, or one "Start together" group, on a list (CardsSkips, CardsStates, CardsTogether boards): show
 * tile, [name], "[show] · [service]" with the state's line, a progress line between [positionText] and [durationText],
 * then back 10, play/pause and forward 10. Tapping the card calls [onOpen].
 * [progress], in 0..1, and [positionText] are read only while the line and time draw, so a tick never recomposes the
 * card, changes its layout or makes TalkBack re-read it. [skips] false shows the skips disabled. [group] holds the
 * letters of a group's tablets, drawn as stacked dots; empty for one tablet. [badge], if set, is a chip after the name,
 * such as "Active", read with the card. [timeline] false drops the time and progress line, for an app that reports no
 * position. [appIcon], if set (a 20 dp [SfAppIcon]), sits before the show and service line; decoration.
 * The card formats nothing and holds no words of its own: [stateLabel] is TalkBack's state for the card ("Playing",
 * "Pausing", "Out of reach"), [playLabel], [backLabel] and [forwardLabel] name the buttons.
 * Motion: only a [SfPlaybackState.Waiting] card loops (its play button's halo or breathe); a confirmed one tints teal
 * and bumps its button once; a problem turns amber without a shake. Under reduced motion, states only crossfade.
 * TalkBack reads the card as one node (name, show, [stateLabel]) in a polite live region, so each state change is
 * spoken once; the state's line is only drawn, as [stateLabel] says it. The tile, dots and times stay out of the tree,
 * and so does a problem title equal to [stateLabel]. [announceNow] makes the region assertive: set it only for a problem right after the parent's own tap,
 * so TalkBack interrupts to say the tap failed.
 */
@Composable
public fun SfPlaybackCard(
    name: String,
    show: String,
    service: String?,
    playing: Boolean,
    progress: () -> Float,
    positionText: () -> String,
    durationText: String?,
    state: SfPlaybackState,
    stateLabel: String,
    playLabel: String,
    backLabel: String,
    forwardLabel: String,
    onTogglePlay: () -> Unit,
    onSkipBack: () -> Unit,
    onSkipForward: () -> Unit,
    onOpen: () -> Unit,
    onTryAgain: () -> Unit,
    modifier: Modifier = Modifier,
    skips: Boolean = true,
    group: List<String> = emptyList(),
    announceNow: Boolean = false,
    badge: String? = null,
    appIcon: (@Composable () -> Unit)? = null,
    timeline: Boolean = true,
) {
    val tone = when (state) {
        is SfPlaybackState.Confirmed -> SfCardTone.Success
        is SfPlaybackState.Problem -> SfCardTone.Warning
        else -> SfCardTone.Default
    }
    val card = modifier.clip(MaterialTheme.shapes.large).clickable(onClick = onOpen).semantics {
        stateDescription = stateLabel
        liveRegion = if (announceNow) LiveRegionMode.Assertive else LiveRegionMode.Polite
    }
    val bump = rememberEntryBump(state is SfPlaybackState.Confirmed)
    val buttons = PlaybackButtons(playLabel, backLabel, forwardLabel, onTogglePlay, onSkipBack, onSkipForward)
    SfCard(card, tone = tone) {
        val line = when (state) {
            is SfPlaybackState.Waiting -> state.line
            is SfPlaybackState.Confirmed -> state.line
            else -> null
        }
        PlaybackHeader(name, listOfNotNull(show, service).joinToString(" · "), line, group, badge, appIcon)
        SfCrossfade(state as? SfPlaybackState.Problem) { problem ->
            if (problem != null) {
                PlaybackProblem(problem, stateLabel, onTryAgain)
            } else {
                PlaybackControls(
                    playing, progress, positionText, durationText,
                    waiting = state is SfPlaybackState.Waiting,
                    bump = { bump.value },
                    skips = skips,
                    buttons = buttons,
                    timeline = timeline,
                )
            }
        }
    }
}

/**
 * The play button's bump (st-bump) each time [confirmed] turns true, but not on the first composition. Held here, not
 * in the controls, so controls that come back from a problem still bump. Nothing under reduced motion.
 */
@Composable
private fun rememberEntryBump(confirmed: Boolean): Animatable<Float, AnimationVector1D> {
    val scale = remember { Animatable(1f) }
    val first = remember { booleanArrayOf(true) }
    val reduced = LocalSfReducedMotion.current
    LaunchedEffect(confirmed) {
        when {
            first[0] -> first[0] = false
            confirmed && !reduced -> scale.animateTo(1f, bumpSpec())
            else -> scale.snapTo(1f) // left Confirmed mid-bump: back to rest, not frozen part-way
        }
    }
    return scale
}

/** Show tile, then a group's dots, the name with its [badge] chip, and the [show] line with the state's [line]. */
@Composable
private fun PlaybackHeader(name: String, show: String, line: String?, group: List<String>, badge: String?, appIcon: (@Composable () -> Unit)?) = Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(SfSpacing.m),
) {
    SfMediaTile(badge = null)
    Column(Modifier.weight(1f)) {
        if (group.isNotEmpty()) GroupDots(group, LocalSfCardColor.current)
        // The chip wraps under the name when both don't fit, so a large font never squeezes the name.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(SfSpacing.s),
            verticalArrangement = Arrangement.spacedBy(SfSpacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            SfText(name, style = SfTextStyle.Label)
            if (badge != null) SfChip(badge)
        }
        // A changed line crosses over; the name stays put. TalkBack gets the show alone, once: the state is the card's
        // stateLabel, and both lines mid-fade would each be read (check 13).
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.xs)) {
            appIcon?.invoke()
            SfCrossfade(listOfNotNull(show, line).joinToString(" · "), Modifier.clearAndSetSemantics { text = AnnotatedString(show) }) {
                SfText(it, style = SfTextStyle.Caption, tone = SfTextTone.Muted)
            }
        }
    }
}

/** A group's tablets as overlapping badges, each ringed in the card's color; decoration, since the name says who. */
@Composable
private fun GroupDots(letters: List<String>, cardColor: Color) = Row(
    Modifier.clearAndSetSemantics {},
    horizontalArrangement = Arrangement.spacedBy(-SfSpacing.s),
) {
    for (letter in letters) {
        SfTabletBadge(letter, SfBadgeKind.CanPlay, letter, Modifier.background(cardColor, CircleShape))
    }
}

/** CardsStates PROBLEM: a "!" mark, the title and reason, and one way out. Never a shake. */
@Composable
private fun PlaybackProblem(problem: SfPlaybackState.Problem, stateLabel: String, onTryAgain: () -> Unit) = Column(
    verticalArrangement = Arrangement.spacedBy(SfSpacing.s),
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
        ProblemMark()
        Column(Modifier.weight(1f)) {
            // The card's state already says it; TalkBack would read "Out of reach" twice.
            SfText(problem.title, if (problem.title == stateLabel) Modifier.clearAndSetSemantics {} else Modifier, style = SfTextStyle.Label)
            SfText(problem.reason, style = SfTextStyle.Caption)
        }
    }
    SfButton(problem.action, onTryAgain, variant = SfButtonVariant.Tonal)
}

/** A "!" in a ring of the content color; decoration, as the title says the same. */
@Composable
private fun ProblemMark() {
    val color = LocalContentColor.current
    Box(
        Modifier.size(SfSizes.icon).border(SfSizes.border, color, CircleShape).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        // Fixed size whatever the font setting, so the mark always fits its ring.
        val size = with(LocalDensity.current) { SfSizes.tabletBadgeLetter.toSp() }
        Text("!", color = color, fontSize = size, lineHeight = size, fontWeight = FontWeight.ExtraBold)
    }
}
