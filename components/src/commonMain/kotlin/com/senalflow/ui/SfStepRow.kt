package com.senalflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/** Where a [SfStepRow] is: not reached yet, the one to do now, or done. */
public enum class SfStepState { Waiting, Active, Done }

/**
 * A numbered step (TabletAccess board): the [number] in a circle, [title] and [supporting]. [SfStepState.Active] is
 * outlined in primary; [SfStepState.Done] fills the circle, draws a check ([SfDrawnCheck]) and shows [doneLabel];
 * [SfStepState.Waiting] is plain and grey. Accessibility reads the active step as selected and a done one with
 * [doneLabel] as its state.
 */
@Composable
public fun SfStepRow(
    number: Int,
    title: String,
    supporting: String,
    state: SfStepState,
    doneLabel: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    val row = when (state) {
        SfStepState.Done -> Modifier.background(colors.background, shape)
        SfStepState.Active -> Modifier.border(SfSizes.border, colors.primary, shape)
        SfStepState.Waiting -> Modifier
    }
    Row(
        modifier.fillMaxWidth().then(row).padding(SfSpacing.m).semantics(mergeDescendants = true) {
            // TalkBack: the current step is "selected" (the platform's own, translated word); a done one says doneLabel.
            selected = state == SfStepState.Active
            if (state == SfStepState.Done) stateDescription = doneLabel
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SfSpacing.m),
    ) {
        val badge = Modifier.size(SfSizes.stepBadge)
        if (state == SfStepState.Done) {
            Box(badge.background(colors.primary, CircleShape), contentAlignment = Alignment.Center) {
                SfDrawnCheck(Modifier.size(SfSizes.stepCheck), tint = colors.onPrimary)
            }
        } else {
            val tint: Color = if (state == SfStepState.Active) colors.primary else colors.outline
            Box(badge.border(SfSizes.border, tint, CircleShape), contentAlignment = Alignment.Center) {
                Text("$number", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = if (state == SfStepState.Active) tint else colors.onSurfaceVariant)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(supporting, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        // Read once, as the row's state, not again as text.
        if (state == SfStepState.Done) Text(doneLabel, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.labelLarge, color = colors.primary)
    }
}
