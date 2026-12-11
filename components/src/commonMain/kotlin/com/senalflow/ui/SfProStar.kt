package com.senalflow.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion

/** Where a household stands with Pro, as the Pro sheet's star tile shows it. */
public enum class SfProStarState { Idle, Waiting, Owned, Problem }

/**
 * The Pro sheet's central object (Pro board): a 64 dp tile with a star. Idle and Problem: the star's outline in primary
 * on primaryContainer, still (a failed payment says so in text beside it, never by shaking). Waiting: the tile breathes
 * ([SfMotion.breathe]) while on screen, the screen's one loop. Owned: the tile turns primary with the star filled; when
 * it turns Owned after the first composition the tint takes [SfMotion.POP_MILLIS], the star bumps once and one ring
 * leaves the tile over [SfMotion.HALO_MILLIS]; then nothing moves. Composed Owned, or under reduced motion, it is
 * drawn owned, still. TalkBack hears only [stateDescription], such as "Not bought" or "Pro".
 */
@Composable
public fun SfProStar(state: SfProStarState, stateDescription: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val owned = state == SfProStarState.Owned
    val done = LocalSfReducedMotion.current || LocalSfPlayed.current
    val initial = remember { booleanArrayOf(true) }
    // Milliseconds since it turned Owned; a star that does not play sits at the end.
    val time = remember(owned) { Animatable(if (owned && !done && !initial[0]) 0f else OWN_MILLIS) }
    SideEffect { initial[0] = false }
    LaunchedEffect(time) { if (time.value < OWN_MILLIS) time.animateTo(OWN_MILLIS, tween(OWN_MILLIS.toInt(), easing = LinearEasing)) }
    val gate = rememberLoopGate()
    val breathe = rememberLoop(SfMotion.breathe, rest = 0f, run = gate.running(state == SfProStarState.Waiting))
    Box(
        modifier
            .then(gate.modifier)
            .size(TILE)
            .clearAndSetSemantics { this.stateDescription = stateDescription }
            .graphicsLayer {
                val s = lerp(1f, BREATHE_SCALE, breathe.value)
                scaleX = s
                scaleY = s
            }
            .drawBehind {
                val corner = CornerRadius(CORNER.toPx())
                val tint = if (owned) SfMotion.easing.transform((time.value / SfMotion.POP_MILLIS).coerceAtMost(1f)) else 0f
                drawRoundRect(lerp(colors.primaryContainer, colors.primary, tint), cornerRadius = corner)
                // st-halo, once: a 3 dp ring the tile's size, growing to 1.45 while fading 0.5 to 0.
                val p = time.value / SfMotion.HALO_MILLIS
                if (owned && p < 1f) {
                    val f = SfMotion.easing.transform(p)
                    val w = HALO_STROKE.toPx()
                    val s = lerp(1f, HALO_SCALE, f)
                    val half = Size(size.width * s - w, size.height * s - w)
                    drawRoundRect(
                        colors.primary, Offset((size.width - half.width) / 2, (size.height - half.height) / 2), half,
                        CornerRadius(corner.x * s), Stroke(w), alpha = lerp(HALO_ALPHA, 0f, f),
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        // One node in every state, so the bump sees the change to Owned.
        Icon(
            if (owned) starFilled else SfIcon.Star.vector, null, Modifier.size(STAR).sfBump(owned, owned && !done),
            if (owned) colors.onPrimary else colors.primary,
        )
    }
}

private val TILE = 64.dp
private val CORNER = 20.dp
private val STAR = 34.dp
private val HALO_STROKE = 3.dp
private const val HALO_SCALE = 1.45f
private const val HALO_ALPHA = 0.5f
private const val BREATHE_SCALE = 1.05f
private const val OWN_MILLIS = SfMotion.HALO_MILLIS.toFloat()
