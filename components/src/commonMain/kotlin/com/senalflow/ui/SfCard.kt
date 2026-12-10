package com.senalflow.ui

import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import com.senalflow.ui.tokens.SfSpacing

/** [Warning] is the amber "needs attention" card (RemoteStates board), for trouble that is not an error. */
public enum class SfCardTone { Default, Warning }

/**
 * A card panel (link card, banner, steps); children are stacked with small gaps. It does not clip, so a burst or a pop
 * inside may draw past its edge, as on the boards. [tone] picks its colors; text inside takes the matching color.
 * [liveRegion] makes TalkBack read the card when it appears or changes, such as a [SfCardTone.Warning] problem.
 */
@Composable
public fun SfCard(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    tone: SfCardTone = SfCardTone.Default,
    liveRegion: LiveRegionMode? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val warning = LocalSfWarning.current
    val color = if (tone == SfCardTone.Warning) warning.container else MaterialTheme.colorScheme.surfaceContainer
    val onColor = if (tone == SfCardTone.Warning) warning.onContainer else contentColorFor(color)
    CompositionLocalProvider(LocalContentColor provides onColor) {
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
