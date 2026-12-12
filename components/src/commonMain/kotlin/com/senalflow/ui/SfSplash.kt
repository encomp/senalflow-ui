package com.senalflow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.util.lerp
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing
import kotlin.math.hypot

/**
 * A splash mark on a square grid of [gridSize] units: a line ([route]) from the dot's home ([dotHome]) to its far end,
 * drawn [stroke] wide. The full splash's dot springs in at the far end and travels [route] backwards, drawing it.
 * The mark nods around [nodCenter] when the dot lands.
 */
public class SfSplashMark(
    internal val gridSize: Float,
    route: Path,
    internal val dotHome: Offset,
    internal val dotRadius: Float,
    internal val stroke: Float,
    internal val nodCenter: Offset,
) {
    internal val route: Path = route
}

/** How the splash gives way to the app. */
public sealed interface SfSplashHandoff {
    /** The mark flies into the header tile that [Modifier.sfSplashTarget] reports, on a [tileColor] square; a fade without one. */
    public class FlyToTile(internal val tileColor: Color, internal val cornerRadius: Float) : SfSplashHandoff

    /** The app opens as a growing circle from the dot. */
    public data object Iris : SfSplashHandoff
}

/** One app's splash: its colors, its name under the mark, the mark, and how it hands off. */
public class SfSplashStyle(
    internal val background: Color,
    internal val dot: Color,
    internal val line: Color,
    internal val name: String,
    internal val mark: SfSplashMark,
    internal val handoff: SfSplashHandoff,
)

/** Whether the full splash has played on this install. Android: [sfSplashMemory]. */
public interface SfSplashMemory {
    public fun fullPlayed(): Boolean
    public fun markFullPlayed()
}

/** Where the header's icon tile sits, in root pixels, so the splash can fly into it. Null when none is shown. */
@Stable
public class SfSplashTarget {
    public var tile: Rect? by mutableStateOf(null)
}

/** Provided by [SfSplashHost]; outside it, [sfSplashTarget] reports nothing. */
public val LocalSfSplashTarget: ProvidableCompositionLocal<SfSplashTarget?> = staticCompositionLocalOf { null }

/** Put on a header's icon tile: the phone's splash flies its mark there. */
public fun Modifier.sfSplashTarget(): Modifier = this.then(SplashTargetElement)

private data object SplashTargetElement : ModifierNodeElement<SplashTargetNode>() {
    override fun create() = SplashTargetNode()
    override fun update(node: SplashTargetNode) = Unit
}

private class SplashTargetNode : Modifier.Node(), CompositionLocalConsumerModifierNode, LayoutAwareModifierNode {
    override fun onPlaced(coordinates: LayoutCoordinates) {
        currentValueOf(LocalSfSplashTarget)?.tile = coordinates.boundsInRoot()
    }
}

internal const val SPLASH_TAG: String = "SfSplash"

/** A slow frame (the app still starting, often on a Fire tablet) moves the splash at most 50 ms, so it slows, never skips. */
internal fun sfSplashAdvance(millis: Int, frameMillis: Long): Int = millis + frameMillis.coerceIn(0, 50).toInt()

// Set once per process: a second activity (Back, then reopen) shows no splash (design 2026-12-12).
private var playedInProcess = false

/** Tests start each case as a fresh process. */
internal fun resetSplashPlayedInProcess() {
    playedInProcess = false
}

/**
 * [content] with the splash over it. [play] is the app's cold-start test (savedInstanceState == null, and not a
 * deep link that should open at once). It plays at most once per process: the full version if [memory] says it never
 * has (and marks it at once), the short one otherwise. A rotation keeps it from replaying. [onDone] runs once when it
 * ends, or at once when it does not play: hold system prompts until then.
 */
@Composable
public fun SfSplashHost(
    style: SfSplashStyle,
    play: Boolean,
    memory: SfSplashMemory,
    onDone: () -> Unit,
    content: @Composable () -> Unit,
) {
    // Saved as an ordinal (-1: none), so a rotation keeps the same length and never decides again.
    // A restore (rotation mid-splash) skips the lambda: the splash then just ends, rather than starting over.
    var restored = true
    val chosen = rememberSaveable {
        restored = false
        val plays = play && !playedInProcess
        playedInProcess = playedInProcess || play
        when {
            !plays -> -1
            memory.fullPlayed() -> SfSplashLength.Short.ordinal
            else -> SfSplashLength.Full.also { memory.markFullPlayed() }.ordinal
        }
    }
    val length = SfSplashLength.entries.getOrNull(chosen)
    var playing by remember { mutableStateOf(length != null && !restored) }
    val finish by rememberUpdatedState(onDone)
    if (!playing) LaunchedEffect(Unit) { finish() }
    val target = remember { SfSplashTarget() }
    CompositionLocalProvider(LocalSfSplashTarget provides target, LocalSfSplashShowing provides playing) {
        Box(Modifier.fillMaxSize()) {
            content()
            if (playing && length != null) SfSplash(style, length, onDone = { playing = false })
        }
    }
}

/** True while [SfSplashHost]'s splash covers the app: a screen that asks for a permission when shown waits for false. */
public val LocalSfSplashShowing: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }

/**
 * The splash itself, playing [length] once from its start; [onDone] at the end. It covers what is under it and is
 * hidden from TalkBack; a tap on it skips straight to the hand-off. Reduced motion shows it drawn, then one fade. Apps use [SfSplashHost].
 */
@Composable
public fun SfSplash(style: SfSplashStyle, length: SfSplashLength, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = sfReducedMotion()
    var millis by remember { mutableIntStateOf(0) }
    val finish by rememberUpdatedState(onDone)
    LaunchedEffect(Unit) {
        var last = withFrameMillis { it }
        val end = sfSplashEnd(length, reduced)
        while (millis < end) {
            val now = withFrameMillis { it }
            millis = sfSplashAdvance(millis, now - last)
            last = now
        }
        finish()
    }
    val frame by remember(length, reduced) { derivedStateOf { sfSplashFrame(millis, length, reduced, style.name.length) } }
    val skip = { millis = maxOf(millis, sfSplashSkipTo(length, reduced)) }
    SfSplashScene(style, LocalSfSplashTarget.current, length, modifier, onTap = skip) { frame }
}

/** The splash at whatever moment [frame] gives; values are read in layout and draw only, so nothing recomposes per frame. */
@Composable
internal fun SfSplashScene(
    style: SfSplashStyle,
    target: SfSplashTarget?,
    length: SfSplashLength,
    modifier: Modifier = Modifier,
    onTap: () -> Unit = {},
    frame: () -> SfSplashFrame,
) {
    val marks = remember(style.mark) { MarkDrawing(style.mark) }
    val places = remember { Places() }
    val fly = style.handoff as? SfSplashHandoff.FlyToTile
    val iris = style.handoff == SfSplashHandoff.Iris
    val grid = style.mark.gridSize
    Box(
        modifier
            .fillMaxSize()
            .testTag(SPLASH_TAG)
            .clearAndSetSemantics {}
            // Takes every touch, so nothing reaches the screen under it; a tap skips ahead.
            .pointerInput(Unit) { detectTapGestures { onTap() } }
            .onPlaced { places.root = it.positionInRoot() }
            .graphicsLayer {
                val f = frame()
                // A fly with no tile to land on fades instead; reduced motion's one fade.
                val flies = fly != null && target?.tile != null
                alpha = f.fade * if (fly != null && !flies) 1f - flyEase(f, length) else 1f
            }
            .drawWithContent {
                val f = frame()
                val flies = fly != null && target?.tile != null
                val background = style.background.copy(alpha = if (flies) 1f - flyEase(f, length) else 1f)
                val open = SfMotion.easing.transform(f.handoff)
                if (iris && open > 0f) {
                    val center = places.mark - places.root + style.mark.dotHome * places.unit
                    val far = hypot(maxOf(center.x, size.width - center.x), maxOf(center.y, size.height - center.y))
                    val hole = Path().apply { addOval(Rect(center, far * open)) }
                    clipPath(hole, ClipOp.Difference) {
                        drawRect(background)
                        this@drawWithContent.drawContent()
                    }
                } else {
                    drawRect(background)
                    drawContent()
                }
            },
    ) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(SfSizes.splashMark)
                    .onPlaced { places.mark = it.positionInRoot(); places.unit = it.size.width / grid }
                    .drawBehind {
                        val f = frame()
                        val tile = target?.tile
                        val progress = if (fly != null && tile != null) flyEase(f, length) else 0f
                        if (fly != null && tile != null && progress > 0f) {
                            val to = lerp(Offset.Zero, tile.topLeft - places.mark, progress)
                            val side = lerp(size.width, tile.width, progress)
                            translate(to.x, to.y) {
                                scale(side / grid, pivot = Offset.Zero) {
                                    drawRoundRect(fly.tileColor.copy(alpha = progress), size = Size(grid, grid), cornerRadius = CornerRadius(fly.cornerRadius))
                                    marks.draw(this, f, style)
                                }
                            }
                        } else {
                            scale(size.width / grid, pivot = Offset.Zero) { marks.draw(this, f, style) }
                        }
                    },
            )
            Spacer(Modifier.height(SfSpacing.s))
            CompositionLocalProvider(LocalContentColor provides style.line) {
                Row(horizontalArrangement = Arrangement.Center) {
                    style.name.forEachIndexed { i, letter ->
                        SfText(
                            letter.toString(),
                            Modifier.graphicsLayer {
                                val f = frame()
                                val leaving = if (fly != null && target?.tile != null) flyEase(f, length) * 2f else 0f
                                alpha = f.letterAlpha(i) * (1f - leaving).coerceIn(0f, 1f)
                                translationY = f.letterRise(i) * SfSizes.splashLetterRise.toPx()
                            },
                            style = SfTextStyle.Headline,
                        )
                    }
                }
            }
        }
    }
}

/** The fly eases over [FLY_MILLIS] of the hand-off. */
private fun flyEase(f: SfSplashFrame, @Suppress("UNUSED_PARAMETER") length: SfSplashLength) =
    SfMotion.easing.transform((f.handoff * HANDOFF_MILLIS / FLY_MILLIS).coerceIn(0f, 1f))

/** Where the splash and its mark sit, in root pixels; written on placement, read in draw. */
private class Places {
    var root = Offset.Zero
    var mark = Offset.Zero
    var unit = 1f
}

private const val TAIL_STROKE_SCALE = 1.75f
private const val TAIL_LENGTH = 0.16f
private const val RING_STROKE_SCALE = 0.2f

/** The mark on its grid at one moment: the line drawn so far, the travelling dot and its tail, or the home dot and its ring. */
private class MarkDrawing(private val mark: SfSplashMark) {
    private val measure = PathMeasure().apply { setPath(mark.route, false) }
    private val length = measure.length
    private val drawn = Path()
    private val tail = Path()
    private val line = Stroke(mark.stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
    private val tailLine = Stroke(mark.stroke * TAIL_STROKE_SCALE, cap = StrokeCap.Round, join = StrokeJoin.Round)
    private val ring = Stroke(mark.stroke * RING_STROKE_SCALE)

    fun draw(scope: DrawScope, f: SfSplashFrame, style: SfSplashStyle) = with(scope) {
        val alpha = f.markAlpha
        scale(f.nod, pivot = mark.nodCenter) {
            // The dot travels the route backwards: it is [dot] from home, and the line is drawn from it to the far end.
            val dot = (1f - f.travel) * length
            drawn.rewind()
            if (measure.getSegment(dot, length, drawn, true)) drawPath(drawn, style.line.copy(alpha = alpha), style = line)
            if (f.travelling) {
                if (f.tailAlpha > 0f) {
                    tail.rewind()
                    if (measure.getSegment(dot, minOf(length, dot + TAIL_LENGTH * length), tail, true)) {
                        drawPath(tail, style.line.copy(alpha = f.tailAlpha), style = tailLine)
                    }
                }
                drawCircle(style.dot, mark.dotRadius * f.dotRadiusScale, measure.getPosition(dot))
            }
        }
        if (f.home) {
            if (f.ringAlpha > 0f) drawCircle(style.dot.copy(alpha = f.ringAlpha * alpha), mark.dotRadius * f.ringScale, mark.dotHome, style = ring)
            drawCircle(style.dot.copy(alpha = alpha), mark.dotRadius * f.homeScale, mark.dotHome)
        }
    }
}

