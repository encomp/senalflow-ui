package com.senalflow.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing
import kotlinx.coroutines.delay

/** Whether a screen reader explores by touch (TalkBack, VoiceView); read live where the platform allows. */
@Composable
internal expect fun sfTouchExploration(): Boolean

/**
 * How long a snackbar holding an action stays: this many milliseconds, or longer if the user's accessibility timeout
 * says so, or null (until the user acts) while a screen reader explores by touch.
 */
@Composable
public fun Long.sfRecommendedHold(): Long? {
    if (sfTouchExploration()) return null
    val manager = LocalAccessibilityManager.current ?: return this
    return manager.calculateRecommendedTimeoutMillis(this, containsIcons = false, containsText = true, containsControls = true)
}

/**
 * The Undo snackbar (J29, Motion picks board): [message] and an [actionLabel] button on an inverse card, at most 560 dp
 * wide, rising 24 dp and fading in over [SfMotion.STATE_CHANGE_MILLIS]. Place it at the bottom of the content, above
 * the nav bar; it pads the system navigation bar and the keyboard itself. After [holdMillis] (use
 * [sfRecommendedHold]) it calls [onTimeout]; null holds until the user acts. A swipe down also calls [onTimeout].
 * TalkBack reads the message once (polite live region); the message offers the action and "Dismiss" as custom actions,
 * and the action stays a button of its own.
 */
@Composable
public fun SfSnackbar(message: String, actionLabel: String, onAction: () -> Unit, onTimeout: () -> Unit, holdMillis: Long?, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val timeout by rememberUpdatedState(onTimeout)
    val action by rememberUpdatedState(onAction)
    LaunchedEffect(holdMillis) {
        if (holdMillis != null) {
            delay(holdMillis)
            timeout()
        }
    }
    val reduced = LocalSfReducedMotion.current
    val shown = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(Unit) { shown.animateTo(1f, tween(SfMotion.STATE_CHANGE_MILLIS, easing = SfMotion.easing)) }
    var dragged by remember { mutableFloatStateOf(0f) }
    val dismissPx = with(LocalDensity.current) { SNACK_RISE.toPx() }
    Box(
        modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(SfSpacing.m),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Row(
            Modifier
                .widthIn(max = SNACK_MAX_WIDTH)
                .fillMaxWidth()
                .heightIn(min = SfSizes.minTouchTarget)
                .graphicsLayer {
                    // st-snack: up from 24 dp below while fading in; a swipe pulls it down.
                    alpha = shown.value
                    translationY = (1 - shown.value) * SNACK_RISE.toPx() + dragged
                }
                .draggable(
                    rememberDraggableState { dragged = (dragged + it).coerceAtLeast(0f) },
                    Orientation.Vertical,
                    onDragStopped = { if (dragged > dismissPx) timeout() else dragged = 0f },
                )
                .background(colors.inverseSurface, RoundedCornerShape(SNACK_CORNER))
                .padding(start = SfSpacing.m, end = SfSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                message,
                Modifier.weight(1f).padding(vertical = SNACK_PAD_V).semantics {
                    // The message is what TalkBack focuses, so the action and dismiss live here; with touch
                    // exploration the hold is null, and this is the only way to dismiss.
                    liveRegion = LiveRegionMode.Polite
                    customActions = listOf(
                        CustomAccessibilityAction(actionLabel) { action(); true },
                        CustomAccessibilityAction(DISMISS_LABEL) { timeout(); true },
                    )
                    dismiss { timeout(); true }
                },
                color = colors.inverseOnSurface,
                style = MaterialTheme.typography.bodyMedium,
            )
            SfContentRipple {
                TextButton(onAction, colors = ButtonDefaults.textButtonColors(contentColor = colors.inversePrimary)) {
                    Text(actionLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Motion picks board: 560 dp at most (Material's widest snackbar), 12 dp corners and 12 dp above and below the text.
private val SNACK_MAX_WIDTH = 560.dp
private val SNACK_CORNER = 12.dp
private val SNACK_PAD_V = 12.dp
private val SNACK_RISE = 24.dp
private const val DISMISS_LABEL = "Dismiss"
