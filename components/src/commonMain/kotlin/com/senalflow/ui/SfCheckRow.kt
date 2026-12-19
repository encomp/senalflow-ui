package com.senalflow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * A row to pick or leave out (StartTitle board's "Play on" rows): a check box, [headline] and an optional [supporting]
 * line. The whole row toggles. A null [onCheckedChange] is the not-selectable look: faded, and read out as disabled.
 * It has no background of its own; put the rows on a card.
 * [trailing] (such as an "In the trip" chip) sits at the row's end, under the text above 150 % font so the text keeps its
 * width; it is part of the row's one click target and of what TalkBack reads, so give it no click of its own.
 */
@Composable
public fun SfCheckRow(
    headline: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val corner = MaterialTheme.shapes.small
    // As SfListItem: at large font sizes trailing content would squeeze the text to a sliver.
    val trailingBelow = trailing != null && LocalDensity.current.fontScale > 1.5f
    val on by animateFloatAsState(if (checked) 1f else 0f, MaterialTheme.motionScheme.fastEffectsSpec(), label = "check")
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = SfSizes.checkRowMinHeight)
            .toggleable(checked, enabled = onCheckedChange != null, role = Role.Checkbox) { onCheckedChange?.invoke(it) }
            .alpha(if (onCheckedChange != null) 1f else NOT_SELECTABLE_ALPHA)
            .padding(horizontal = SfSpacing.m),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SfSpacing.m),
    ) {
        Canvas(Modifier.size(SfSizes.checkBox)) {
            val radius = CornerRadius(corner.topStart.toPx(size, this))
            val border = SfSizes.border.toPx()
            // Unchecked: a 2 dp outline. Checked: filled primary with a white check (board's 16 px check in 26).
            drawRoundRect(colors.outline, Offset(border / 2, border / 2), Size(size.width - border, size.height - border), radius, style = Stroke(border), alpha = 1 - on)
            drawRoundRect(colors.primary, cornerRadius = radius, alpha = on)
            val unit = size.minDimension * CHECK / 24
            val inset = (size.minDimension - unit * 24) / 2
            drawCheck(colors.onPrimary, 1f, Offset(inset, inset), unit, CHECK_STROKE, on)
        }
        Column(Modifier.weight(1f)) {
            Text(headline, style = MaterialTheme.typography.titleMedium)
            if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            if (trailingBelow) Box(Modifier.fillMaxWidth().padding(top = SfSpacing.xs), contentAlignment = Alignment.CenterEnd) { trailing?.invoke() }
        }
        if (!trailingBelow) trailing?.invoke()
    }
}

// Board: a row that cannot be picked is at 55 %; the check is 16 of the box's 26 with a 3-unit stroke.
private const val NOT_SELECTABLE_ALPHA = 0.55f
private const val CHECK = 16f / 26f
private const val CHECK_STROKE = 3f
