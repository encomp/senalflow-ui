package com.senalflow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * A row to pick one of several (PlayLinkAttach board): a ring, [headline] and an optional [supporting] line. The whole
 * row selects. A null [onSelect] is the not-selectable look: faded, and read out as disabled. Callers wrap the rows in
 * `Modifier.selectableGroup()`. It has no background of its own; put the rows on a card.
 */
@Composable
public fun SfRadioRow(
    headline: String,
    selected: Boolean,
    onSelect: (() -> Unit)?,
    modifier: Modifier = Modifier,
    supporting: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val on by animateFloatAsState(if (selected) 1f else 0f, MaterialTheme.motionScheme.fastEffectsSpec(), label = "radio")
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = SfSizes.checkRowMinHeight)
            .selectable(selected, enabled = onSelect != null, role = Role.RadioButton) { onSelect?.invoke() }
            .alpha(if (onSelect != null) 1f else NOT_SELECTABLE_ALPHA)
            .padding(horizontal = SfSpacing.m),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SfSpacing.m),
    ) {
        Canvas(Modifier.size(SfSizes.radio)) {
            val border = SfSizes.border.toPx()
            drawCircle(lerp(colors.outline, colors.primary, on), (size.minDimension - border) / 2, style = Stroke(border))
            drawCircle(colors.primary, SfSizes.radioDot.toPx() / 2, Offset(size.width / 2, size.height / 2), alpha = on)
        }
        Column(Modifier.weight(1f)) {
            Text(headline, style = MaterialTheme.typography.titleMedium)
            if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
    }
}

// Same as SfCheckRow: a row that cannot be picked is at 55 %.
private const val NOT_SELECTABLE_ALPHA = 0.55f
