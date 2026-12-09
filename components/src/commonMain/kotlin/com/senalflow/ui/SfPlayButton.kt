package com.senalflow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes

/**
 * The big coral play/pause button inside its ring (Remote board). Shows the pause icon while [playing];
 * [contentDescription] names the action (Play or Pause).
 * Paused, it breathes ([SfMotion.breathe]); playing, two halo rings leave it ([SfMotion.halo]); the icons swap with a
 * fade and a quarter turn, and a press shrinks it. Disabled is the grey, faded look of the offline frame, and still.
 */
// shortcut: no progress arc (the skeleton has no playback position) and no breathing shadow; add both in tier 1.
@Composable
public fun SfPlayButton(
    playing: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val gate = rememberLoopGate()
    val breathe = rememberLoop(SfMotion.breathe, rest = 0f, run = gate.running(enabled && !playing))
    val halos = List(HALOS) { rememberLoop(SfMotion.halo(it), rest = 1f, run = gate.running(enabled && playing)) }
    val shown by animateFloatAsState(if (playing) 1f else 0f, motion.defaultEffectsSpec(), label = "icon")
    val turn by animateFloatAsState(if (playing) 1f else 0f, motion.defaultSpatialSpec(), label = "turn")
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) PRESSED_SCALE else 1f, motion.fastSpatialSpec(), label = "press")
    Box(modifier.then(gate.modifier).size(SfSizes.playRing).alpha(if (enabled) 1f else DISABLED_ALPHA), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = SfSizes.playRingStroke.toPx()
            drawCircle(colors.surfaceContainerHigh, radius = size.minDimension / 2 - stroke, style = Stroke(stroke))
            // st-halo: a 2 dp coral ring the button's size, growing to 1.4 while fading 0.6 to 0.
            val r = SfSizes.playButton.toPx() / 2
            for (halo in halos) {
                val p = halo.value
                // 0 is also the second halo's wait (its start offset), when the board shows nothing.
                if (p > 0f) drawCircle(colors.tertiary, radius = r * lerp(1f, 1.4f, p), alpha = lerp(0.6f, 0f, p), style = Stroke(SfSizes.border.toPx()))
            }
        }
        Surface(
            onClick = onClick,
            modifier = Modifier.size(SfSizes.playButton).graphicsLayer {
                // st-breathe: 1 to 1.035 and back.
                val s = press * lerp(1f, BREATHE_SCALE, breathe.value)
                scaleX = s
                scaleY = s
            },
            enabled = enabled,
            shape = CircleShape,
            color = if (enabled) colors.tertiaryContainer else colors.outline,
            contentColor = colors.onTertiaryContainer,
            interactionSource = interaction,
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Only the icon for the current state is read out; the other is fading away.
                PlayIcon(SfIcon.Play, if (playing) null else contentDescription, visible = { 1 - shown }, turn = { turn })
                PlayIcon(SfIcon.Pause, if (playing) contentDescription else null, visible = { shown }, turn = { 1 - turn })
            }
        }
    }
}

/** st-ico: the hidden icon is faded out, at 0.4 scale and turned -90 degrees. */
@Composable
private fun PlayIcon(icon: SfIcon, description: String?, visible: () -> Float, turn: () -> Float) = SfIconImage(
    icon,
    contentDescription = description,
    modifier = Modifier.size(SfSizes.playIcon).graphicsLayer {
        alpha = visible()
        val s = lerp(1f, 0.4f, turn())
        scaleX = s
        scaleY = s
        rotationZ = -90f * turn()
    },
)

/** The offline frame fades its controls to 0.4. */
internal const val DISABLED_ALPHA = 0.4f
private const val HALOS = 2
private const val BREATHE_SCALE = 1.035f
private const val PRESSED_SCALE = 0.92f
