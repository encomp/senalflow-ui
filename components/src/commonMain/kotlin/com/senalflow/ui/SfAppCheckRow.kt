package com.senalflow.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * One app to set up: an optional [leading] app icon, the app's name ([headline]) with an optional amber [tag] ("New"),
 * two lines of steps ([supporting]), an optional amber [problem] line, then the [action] (an "Open" [SfButton]) and a
 * separate 48 dp Done tick. Only the tick toggles, as the row holds a button; TalkBack hears it as "[headline] done".
 * The text is one focus stop (the problem line a second, read alone when it appears), then the action, then the tick.
 * Made for tablet widths: below 150 % font the text shares its line with the action and tick; above, they move under it.
 * Checking fills and draws the tick over [SfMotion.STATE_CHANGE_MILLIS] and scales it from 1.15 to 1 over
 * [SfMotion.POP_MILLIS]; unchecking reverses the fill without the scale. A ticked row fades its tag out. The problem
 * slides open and is read politely when it appears. Reduced motion: no pop and the tick fills at once;
 * the problem fades in place instead of sliding, and the tag still fades.
 * It has no background of its own; put the rows on a card.
 */
@Composable
public fun SfAppCheckRow(
    headline: String,
    supporting: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    action: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable (() -> Unit)? = null,
    tag: String? = null,
    problem: String? = null,
) {
    val reduced = sfReducedMotion()
    // Fades stay under reduced motion (only bumps and slides go): the tag fades either way.
    val fade = tween<Float>(SfMotion.STATE_CHANGE_MILLIS, easing = SfMotion.easing)
    // As SfListItem: at large font the text would be squeezed to a sliver, so it takes the whole line and the rest wraps.
    val wrap = LocalDensity.current.fontScale > 1.5f
    FlowRow(
        modifier.fillMaxWidth().heightIn(min = SfSizes.checkRowMinHeight).padding(horizontal = SfSpacing.m, vertical = SfSpacing.s),
        horizontalArrangement = Arrangement.spacedBy(SfSpacing.m, Alignment.End),
        verticalArrangement = Arrangement.spacedBy(SfSpacing.s, Alignment.CenterVertically),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            (if (wrap) Modifier.fillMaxWidth() else Modifier.weight(1f)).semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SfSpacing.m),
        ) {
            leading?.invoke()
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
                    Text(headline, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.titleMedium)
                    AnimatedVisibility(tag != null && !checked, enter = fadeIn(fade), exit = fadeOut(fade)) {
                        // Keeps the last tag while it fades out.
                        val last = remember { Holder(tag) }.also { if (tag != null) it.value = tag }
                        AmberTag(last.value.orEmpty())
                    }
                }
                Text(supporting, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ProblemLine(problem, reduced)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            action()
            Tick(headline, checked, onCheckedChange, reduced)
        }
    }
}

private class Holder(var value: String?)

@Composable
private fun ProblemLine(problem: String?, reduced: Boolean) {
    val amber = LocalSfWarning.current.onContainer
    val last = remember { Holder(problem) }.also { if (problem != null) it.value = problem }
    val ms = SfMotion.STATE_CHANGE_MILLIS
    AnimatedVisibility(
        problem != null,
        // Reduced motion: a fade in place instead of the slide.
        enter = if (reduced) fadeIn(tween(ms)) else expandVertically(tween(ms, easing = SfMotion.easing)) + fadeIn(tween(ms)),
        exit = if (reduced) fadeOut(tween(ms)) else shrinkVertically(tween(ms, easing = SfMotion.easing)) + fadeOut(tween(ms)),
    ) {
        // Its own merged node, so the live region announces the problem alone, not the name and steps around it.
        Row(
            Modifier.padding(top = SfSpacing.xs).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SfSpacing.s),
        ) {
            SfIconImage(SfIcon.Alert, null, Modifier.size(SfSizes.icon), amber)
            Text(last.value.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = amber)
        }
    }
}

/** SfChip's pill in the needs-attention amber, with no dot: a plain label. */
@Composable
private fun AmberTag(text: String) {
    val (fill, ink) = sfCardColors(SfCardTone.Warning)
    Surface(shape = CircleShape, color = fill, contentColor = ink) {
        Text(text, Modifier.padding(horizontal = SfSpacing.m - SfSpacing.xs, vertical = SfSpacing.xs + SfSpacing.xs / 2), style = MaterialTheme.typography.labelMedium)
    }
}

/** SfCheckRow's box in a 48 dp toggle of its own. */
@Composable
private fun Tick(headline: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, reduced: Boolean) {
    val colors = MaterialTheme.colorScheme
    val corner = MaterialTheme.shapes.small
    val on by animateFloatAsState(if (checked) 1f else 0f, if (reduced) snap() else tween(SfMotion.STATE_CHANGE_MILLIS, easing = SfMotion.easing), label = "tick")
    val scale = remember { Animatable(1f) }
    val first = remember { mutableStateOf(true) }
    LaunchedEffect(checked) {
        // No pop for the state the row is first shown in, nor for an uncheck.
        if (first.value) { first.value = false; return@LaunchedEffect }
        if (checked && !reduced) {
            scale.snapTo(POP_FROM)
            scale.animateTo(1f, tween(SfMotion.POP_MILLIS, easing = SfMotion.easing))
        } else {
            scale.snapTo(1f)
        }
    }
    Box(
        Modifier.size(SfSizes.minTouchTarget)
            .toggleable(checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .semantics { contentDescription = "$headline done" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(SfSizes.checkBox).graphicsLayer { scaleX = scale.value; scaleY = scale.value }) {
            val radius = CornerRadius(corner.topStart.toPx(size, this))
            val border = SfSizes.border.toPx()
            drawRoundRect(colors.outline, Offset(border / 2, border / 2), Size(size.width - border, size.height - border), radius, style = Stroke(border), alpha = 1 - on)
            drawRoundRect(colors.primary, cornerRadius = radius, alpha = on)
            val unit = size.minDimension * CHECK / 24
            val inset = (size.minDimension - unit * 24) / 2
            if (on > 0f) drawCheck(colors.onPrimary, on, Offset(inset, inset), unit, CHECK_STROKE, 1f)
        }
    }
}

// SfCheckRow's check: 16 of the box's 26 with a 3-unit stroke. The pop starts 15 % large.
private const val CHECK = 16f / 26f
private const val CHECK_STROKE = 3f
private const val POP_FROM = 1.15f
