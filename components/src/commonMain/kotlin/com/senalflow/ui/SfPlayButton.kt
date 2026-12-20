package com.senalflow.ui

import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfTextSizes
import androidx.compose.material3.Text
import androidx.compose.runtime.key
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.senalflow.ui.tokens.SfSizes

/**
 * The big coral play/pause button inside its ring (Remote board). Shows the pause icon while [playing];
 * [contentDescription] names the action (Play or Pause). [progress], in 0..1, fills the ring clockwise from 12 o'clock
 * (st-fill); null leaves the ring empty, for content of unknown length.
 * Its size comes from [modifier]: up to [SfSizes.playRing], shrinking ring and button together to fit the room it is
 * given, but the button never goes under [SfSizes.minTouchTarget].
 * Paused, it breathes ([SfMotion.breathe]) over a still shadow; playing, two halo rings leave it ([SfMotion.halo]); the
 * icons swap with a fade and a quarter turn, and a press shrinks it. Disabled is the grey, faded look of the offline
 * frame, and still.
 * [count], when not null, shows that number (the 3-2-1 before a shared start) in place of the icon; each new number pops
 * in. The number is never read out: the button keeps [contentDescription]. [still] stops the breathe and the halos, for
 * a screen whose one loop is somewhere else (J21).
 */
@Composable
public fun SfPlayButton(
    playing: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    progress: Float? = null,
    count: Int? = null,
    still: Boolean = false,
) {
    val ring: (() -> Float)? = progress?.let { p -> { p } }
    PlayButton(playing, onClick, contentDescription, modifier, enabled, ring, count, still)
}

/**
 * [SfPlayButton] without its ring, for a small row (the playback card): the coral disc fills [modifier]'s size (never
 * under [SfSizes.minTouchTarget]), and keeps its breathe, halo and press.
 */
@Composable
internal fun SfCompactPlayButton(
    playing: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier,
    still: Boolean,
): Unit = PlayButton(playing, onClick, contentDescription, modifier, enabled = true, progress = null, count = null, still = still, compact = true)

/**
 * [SfPlayButton] for a ring that moves every frame: [progress] is read only while the ring draws, so a playing show
 * redraws the ring without recomposing the caller or the button. Not nullable, so `progress = null` still means the
 * Float overload (source compatible); for an empty ring use that one.
 */
@Composable
public fun SfPlayButton(
    playing: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    progress: () -> Float,
    count: Int? = null,
    still: Boolean = false,
): Unit = PlayButton(playing, onClick, contentDescription, modifier, enabled, progress, count, still)

@Composable
private fun PlayButton(
    playing: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier,
    enabled: Boolean,
    progress: (() -> Float)?,
    count: Int?,
    still: Boolean,
    compact: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val gate = rememberLoopGate()
    val breathing = gate.running(enabled && !playing && !still)
    val breathe = rememberLoop(SfMotion.breathe, rest = 0f, run = breathing)
    val shadow = playShadow(if (playing) PlayState.Playing else if (breathing) PlayState.Breathing else PlayState.Paused)
    val haloing = steady(gate.running(enabled && playing && !still))
    val halos = List(HALOS) { rememberLoop(SfMotion.halo(it), rest = 1f, run = haloing) }
    val shown by animateFloatAsState(if (playing) 1f else 0f, motion.defaultEffectsSpec(), label = "icon")
    val turn by animateFloatAsState(if (playing) 1f else 0f, motion.defaultSpatialSpec(), label = "turn")
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // The button's measured width, read only by the shadow's draw.
    var buttonPx by remember { mutableIntStateOf(0) }
    val press by animateFloatAsState(if (pressed) PRESSED_SCALE else 1f, motion.fastSpatialSpec(), label = "press")
    val ring = modifier.then(gate.modifier).sizeIn(maxWidth = SfSizes.playRing, maxHeight = SfSizes.playRing).aspectRatio(1f)
    Box(ring.alpha(if (enabled) 1f else DISABLED_ALPHA), contentAlignment = Alignment.Center) {
        // The ring and halo are decoration; the button says Play or Pause.
        Canvas(Modifier.fillMaxSize().clearAndSetSemantics {}) {
            val scale = size.minDimension / SfSizes.playRing.toPx()
            val stroke = SfSizes.playRingStroke.toPx()
            val track = SfSizes.playRingTrack.toPx() * scale / 2
            if (!compact) drawCircle(colors.surfaceContainerHigh, radius = track, style = Stroke(stroke))
            if (progress != null) {
                // st-fill: primary, round cap, clockwise from 12 o'clock.
                drawArc(
                    colors.primary, startAngle = -90f, sweepAngle = 360f * progress().coerceIn(0f, 1f), useCenter = false,
                    topLeft = center - Offset(track, track), size = Size(track * 2, track * 2),
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            // st-halo: a 2 dp coral ring the button's size, growing to 1.4 while fading 0.6 to 0.
            val disc = if (compact) size.minDimension else SfSizes.playButton.toPx() * scale
            val r = max(disc, SfSizes.minTouchTarget.toPx()) / 2
            for (halo in halos) {
                val p = halo.value
                // 0 is also the second halo's wait (its start offset), when the board shows nothing.
                if (p > 0f) drawCircle(colors.tertiary, radius = r * lerp(1f, 1.4f, p), alpha = lerp(0.6f, 0f, p), style = Stroke(SfSizes.border.toPx()))
            }
        }
        SfContentRipple { // filled coral: a teal ripple would not read on it
        Surface(
            onClick = onClick,
            modifier = Modifier
                .sizeIn(minWidth = SfSizes.minTouchTarget, minHeight = SfSizes.minTouchTarget)
                .fillMaxSize(if (compact) 1f else SfSizes.playButton / SfSizes.playRing)
                .graphicsLayer {
                    // st-breathe: 1 to 1.035 and back.
                    val s = press * lerp(1f, BREATHE_SCALE, breathe.value)
                    scaleX = s
                    scaleY = s
                }
                .onSizeChanged { buttonPx = it.width }
                .dropShadow(CircleShape) {
                    // Scaled with the button, so a compact ring keeps it off its neighbours. Constant per state: the
                    // shadow cache keeps a bitmap per distinct radius and alpha, so animating them leaked one a frame (T1).
                    // shortcut: DropShadow cuts its blur off at `radius` past the button, a faint 1-3/255 edge; draw our own blurred circle if it ever shows.
                    val scale = if (buttonPx == 0) 1f else buttonPx / SfSizes.playButton.toPx()
                    radius = shadow.radius.toPx() * scale
                    offset = Offset(0f, shadow.offsetY.toPx() * scale)
                    color = colors.tertiaryContainer
                    alpha = if (enabled) shadow.alpha else 0f
                },
            enabled = enabled,
            shape = CircleShape,
            color = if (enabled) colors.tertiaryContainer else colors.outline,
            contentColor = colors.onTertiaryContainer,
            interactionSource = interaction,
        ) {
            if (count != null) {
                Box(Modifier.semantics { this.contentDescription = contentDescription }, contentAlignment = Alignment.Center) {
                    // A new node per number, so each one pops in; spec 7: the count is never read.
                    key(count) {
                        Text(
                            count.toString(),
                            Modifier.sfEnter(kind = SfEnter.Pop).clearAndSetSemantics {},
                            color = colors.onTertiary,
                            fontSize = SfTextSizes.playCount,
                            lineHeight = SfTextSizes.playCount,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            } else {
                Box(contentAlignment = Alignment.Center) {
                    // Only the icon for the current state is read out; the other is fading away.
                    PlayIcon(SfIcon.Play, if (playing) null else contentDescription, visible = { 1 - shown }, turn = { turn })
                    PlayIcon(SfIcon.Pause, if (playing) contentDescription else null, visible = { shown }, turn = { 1 - turn })
                }
            }
        }
        }
    }
}

/** st-ico: the hidden icon is faded out, at 0.4 scale and turned -90 degrees. */
@Composable
private fun PlayIcon(icon: SfIcon, description: String?, visible: () -> Float, turn: () -> Float) = SfIconImage(
    icon,
    contentDescription = description,
    modifier = Modifier.fillMaxSize(SfSizes.playIcon / SfSizes.playButton).graphicsLayer {
        alpha = visible()
        val s = lerp(1f, 0.4f, turn())
        scaleX = s
        scaleY = s
        rotationZ = -90f * turn()
    },
)

/** The play button's look for its drop shadow: still and paused, breathing (paused), or playing. */
internal enum class PlayState { Paused, Breathing, Playing }

/** One state's drop shadow: blur [radius], downward [offsetY] and [alpha], all at the full-size button. */
internal data class PlayShadow(val radius: Dp, val offsetY: Dp, val alpha: Float)

/** st-breathe's shadow, 0 6 18 at 0.28 (still) and 0 10 28 at 0.42 (breathing); playing, 0 14 34 at 0.45. */
internal fun playShadow(state: PlayState): PlayShadow = when (state) {
    PlayState.Paused -> PlayShadow(18.dp, 6.dp, 0.28f)
    PlayState.Breathing -> PlayShadow(28.dp, 10.dp, 0.42f)
    PlayState.Playing -> PlayShadow(34.dp, 14.dp, 0.45f)
}

/** The offline frame fades its controls to 0.4. */
internal const val DISABLED_ALPHA = 0.4f
private const val HALOS = 2
private const val BREATHE_SCALE = 1.035f
private const val PRESSED_SCALE = 0.92f
