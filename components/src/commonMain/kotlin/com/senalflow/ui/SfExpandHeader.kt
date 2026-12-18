package com.senalflow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * The header of a card that opens and closes: optional [leading], [title], a muted [summary] and a chevron that
 * turns over when [expanded]. The whole row is the button. TalkBack hears [expandedLabel] or [collapsedLabel]; pass
 * the app's own strings. [contentPadding] sits inside the tap area, so the ripple still
 * fills the row. It has no background of its own; put it on a card.
 */
@Composable
public fun SfExpandHeader(
    title: String,
    summary: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    expandedLabel: String = "Expanded",
    collapsedLabel: String = "Collapsed",
    contentPadding: PaddingValues = PaddingValues(start = SfSpacing.m),
) {
    val turn by animateFloatAsState(
        if (expanded) 180f else 0f,
        if (LocalSfReducedMotion.current) snap() else tween(SfMotion.STATE_CHANGE_MILLIS, easing = SfMotion.easing),
        label = "chevron",
    )
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = SfSizes.expandHeaderMinHeight)
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics(mergeDescendants = true) { stateDescription = if (expanded) expandedLabel else collapsedLabel }
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SfSpacing.m),
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            SfText(title, style = SfTextStyle.Title)
            SfText(summary, style = SfTextStyle.Caption, tone = SfTextTone.Muted)
        }
        Box(Modifier.size(SfSizes.minTouchTarget), Alignment.Center) {
            SfIconImage(SfIcon.ChevronDown, null, Modifier.size(SfSizes.icon).rotate(turn))
        }
    }
}
