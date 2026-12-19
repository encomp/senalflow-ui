package com.senalflow.ui

import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSpacing

/**
 * [Warning] is the amber "needs attention" card (RemoteStates board), for trouble that is not an error; [Success] is the
 * teal tint of a confirmed change (CardsStates board).
 */
public enum class SfCardTone { Default, Warning, Success }

/**
 * A card panel (link card, banner, steps); children are stacked with small gaps. It does not clip, so a burst or a pop
 * inside may draw past its edge, as on the boards. [tone] picks its colors; text inside takes the matching color.
 * [liveRegion] makes TalkBack read the card when it appears or changes, such as a [SfCardTone.Warning] problem.
 * A tone change fades its colors over [SfMotion.STATE_CHANGE_LONG_MILLIS] (at once under reduced motion).
 */
@Composable
public fun SfCard(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    tone: SfCardTone = SfCardTone.Default,
    liveRegion: LiveRegionMode? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val target = sfCardColors(tone)
    // A tint to teal or amber (spec 7): STATE_CHANGE_LONG, a jump under reduced motion.
    val spec: AnimationSpec<Color> = if (LocalSfReducedMotion.current) snap() else tween(SfMotion.STATE_CHANGE_LONG_MILLIS, easing = SfMotion.easing)
    val color by animateColorAsState(target.first, spec, label = "card")
    val onColor by animateColorAsState(target.second, spec, label = "onCard")
    CompositionLocalProvider(LocalContentColor provides onColor, LocalSfCardColor provides color) {
        Column(
            modifier.semantics {
                isTraversalGroup = true
                if (liveRegion != null) this.liveRegion = liveRegion
            }.background(color, MaterialTheme.shapes.large).padding(SfSpacing.m),
            verticalArrangement = Arrangement.spacedBy(SfSpacing.s),
            horizontalAlignment = horizontalAlignment,
            content = content,
        )
    }
}

/** The card's container color as it is drawn now, mid-fade included, for parts that must match it. */
internal val LocalSfCardColor = compositionLocalOf { Color.Unspecified }

/** The container and content colors of a card in [tone]. */
@Composable
internal fun sfCardColors(tone: SfCardTone): Pair<Color, Color> {
    val colors = MaterialTheme.colorScheme
    val warning = LocalSfWarning.current
    return when (tone) {
        SfCardTone.Default -> colors.surfaceContainer to contentColorFor(colors.surfaceContainer)
        SfCardTone.Warning -> warning.container to warning.onContainer
        SfCardTone.Success -> colors.primaryContainer to colors.onPrimaryContainer
    }
}
