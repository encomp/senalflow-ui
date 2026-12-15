package com.senalflow.ui

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** True when motion is reduced: loops stop and state changes jump. Set once, by [SfTheme]. */
internal val LocalSfReducedMotion = staticCompositionLocalOf { false }

/** The system's "remove animations" setting, read live: Android's animator duration scale 0, or iOS (see its actual). */
@Composable
internal expect fun systemReducedMotion(): Boolean

/** True inside an [SfPlayOnce] whose motion has already played: one-shot motion shows its end state. */
internal val LocalSfPlayed = staticCompositionLocalOf { false }

/**
 * One-shot motion inside (entry, pop, success burst, a link drawing in) plays once per [key]. After a configuration
 * change or a restored state it shows its end state instead of playing again; loops keep running.
 * Limit: anything attached inside it after its first frame gets no entry motion, so do not wrap a list that grows.
 */
@Composable
public fun SfPlayOnce(key: Any?, content: @Composable () -> Unit) {
    var played by rememberSaveable(key) { mutableStateOf(false) }
    LaunchedEffect(key) { played = true }
    CompositionLocalProvider(LocalSfPlayed provides (played || LocalSfPlayed.current), content = content)
}

/** Every one-shot spec is a jump. */
internal object InstantMotionScheme : MotionScheme {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = snap()
}

/**
 * Whether the motion here has already played: true inside an [SfPlayOnce] after its first frame (so after a
 * configuration change or a restored state), when one-shot motion should show its end state.
 */
@Composable
public fun sfPlayed(): Boolean = LocalSfPlayed.current

/** Tells an app-drawn loop whether it is on screen. Attach [modifier] to the thing that loops; see [loop]. */
public class SfLoopGate internal constructor() {
    internal val gate = LoopGate()

    /** Attach to the looping node: the loop runs only while any part of it is visible. */
    public val modifier: Modifier get() = gate.modifier
}

/** Remembers an [SfLoopGate] for this composition. */
@Composable
public fun rememberSfLoopGate(): SfLoopGate = remember { SfLoopGate() }

/**
 * A looping value from 0 to 1 per [spec] while [active], this gate's [SfLoopGate.modifier] is on screen and motion is
 * not reduced; otherwise [rest]. Read it in draw or graphicsLayer only (never in composition), so a frame redraws the
 * node and recomposes nothing.
 */
@Composable
public fun SfLoopGate.loop(spec: InfiniteRepeatableSpec<Float>, rest: Float = 0f, active: Boolean = true): State<Float> =
    rememberLoop(spec, rest, gate.running(active))

/** Whether a looping component is on screen; loops run only then (no work off screen). */
internal class LoopGate {
    var onScreen by mutableStateOf(false)
    val modifier: Modifier = Modifier.onVisibilityChanged(minFractionVisible = MIN_VISIBLE) { onScreen = it }
}

@Composable
internal fun rememberLoopGate(): LoopGate = remember { LoopGate() }

/** [active] (the component wants its loop), on screen, and motion not reduced. */
@Composable
internal fun LoopGate.running(active: Boolean): Boolean = active && onScreen && !LocalSfReducedMotion.current

/**
 * A looping value from 0 to 1 that runs only while [run], else sits at [rest]. Read it in draw or graphicsLayer only,
 * so a frame redraws the component and recomposes nothing.
 */
@Composable
internal fun rememberLoop(spec: InfiniteRepeatableSpec<Float>, rest: Float, run: Boolean): State<Float> {
    val value = remember { mutableFloatStateOf(rest) }
    val latest by rememberUpdatedState(spec)
    LaunchedEffect(run) {
        value.floatValue = rest
        if (!run) return@LaunchedEffect
        // Infinite-animation frames: a test that waits for idle cancels these (the value stays at rest) instead of hanging.
        val loop = TargetBasedAnimation(latest, Float.VectorConverter, 0f, 1f)
        val start = withInfiniteAnimationFrameNanos { it }
        try {
            while (true) withInfiniteAnimationFrameNanos { now -> value.floatValue = loop.getValueFromNanos(now - start) }
        } finally {
            value.floatValue = rest
        }
    }
    return value
}

/**
 * A one-shot value from 0 to 1 played once when first composed, or again whenever [key] changes; under reduced
 * motion, or once played ([SfPlayOnce]), it is 1 at once. [delayMillis] waits first.
 */
@Composable
internal fun rememberOnce(key: Any?, spec: AnimationSpec<Float>, delayMillis: Int = 0): State<Float> {
    val done = LocalSfReducedMotion.current || LocalSfPlayed.current
    val value = remember(key) { Animatable(if (done) 1f else 0f) }
    LaunchedEffect(value) {
        if (value.value < 1f) {
            delay(delayMillis.toLong())
            value.animateTo(1f, spec)
        }
    }
    return value.asState()
}

/** A progress fill over [durationMillis] with [SfMotion.progressEasing], such as a ring between ticks; a jump under reduced motion. */
@Composable
public fun sfProgressSpec(durationMillis: Int): AnimationSpec<Float> =
    if (LocalSfReducedMotion.current) snap() else tween(durationMillis, easing = SfMotion.progressEasing)

/**
 * How an item comes in: [Rise] fades in while rising (st-rise), [Fade] only fades (st-fade), [Pop] scales up with a
 * little turn (st-pop), [Morph] grows from 0.42 while fading in (st-grow), [Sheet] rises from its own height, opaque
 * ([SfMotion.SHEET_MILLIS]), [Drop] falls in from 36 dp above while fading in (st-drop, [SfMotion.DROP_MILLIS]).
 */
public enum class SfEnter { Rise, Fade, Pop, Morph, Sheet, Drop }

/**
 * Plays an entry motion once when this item is first shown, [order] staggering a list (Main board: order 0 at once,
 * then 120, 200, 280 ms). Under reduced motion, or once played ([SfPlayOnce]), the item just appears. Animates in the placement layer, so it never recomposes.
 */
public fun Modifier.sfEnter(order: Int = 0, kind: SfEnter = SfEnter.Rise): Modifier = this then SfEnterElement(order, kind)

private data class SfEnterElement(val order: Int, val kind: SfEnter) : ModifierNodeElement<SfEnterNode>() {
    override fun create() = SfEnterNode(order, kind)
    override fun update(node: SfEnterNode) {
        node.order = order
        node.kind = kind
    }
}

private class SfEnterNode(var order: Int, var kind: SfEnter) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {
    private var progress = Animatable(1f)

    override fun onAttach() {
        if (currentValueOf(LocalSfReducedMotion) || currentValueOf(LocalSfPlayed)) return
        // Hidden from the very first frame, before the launched animation gets to run.
        progress = Animatable(0f)
        val millis = when (kind) {
            SfEnter.Rise -> SfMotion.ARRIVE_MILLIS
            SfEnter.Fade -> SfMotion.STATE_CHANGE_MILLIS
            SfEnter.Pop -> SfMotion.POP_MILLIS
            SfEnter.Morph -> SfMotion.MORPH_MILLIS
            SfEnter.Sheet -> SfMotion.SHEET_MILLIS
            SfEnter.Drop -> SfMotion.DROP_MILLIS
        }
        val wait = if (order == 0) 0 else SfMotion.ENTER_FIRST_MILLIS + (order - 1) * SfMotion.ENTER_STAGGER_MILLIS
        coroutineScope.launch {
            delay(wait.toLong())
            progress.animateTo(1f, tween(millis, easing = if (kind == SfEnter.Pop || kind == SfEnter.Morph) LinearEasing else SfMotion.easing))
        }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        val rise = SfSizes.enterRise.toPx()
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                // Fade without an offscreen buffer, which would clip children that draw past their bounds (the burst).
                compositingStrategy = CompositingStrategy.ModulateAlpha
                val p = progress.value
                when (kind) {
                    SfEnter.Rise -> {
                        alpha = p
                        translationY = (1 - p) * rise
                    }
                    SfEnter.Fade -> alpha = p
                    SfEnter.Pop -> {
                        val pop = pop(p)
                        alpha = pop.alpha
                        scaleX = pop.scale
                        scaleY = pop.scale
                        rotationZ = pop.rotation
                    }
                    SfEnter.Sheet -> translationY = (1 - p) * placeable.height
                    SfEnter.Drop -> {
                        val d = drop(p)
                        alpha = d.alpha
                        translationY = d.offsetDp.dp.toPx()
                    }
                    SfEnter.Morph -> {
                        val m = morph(p)
                        alpha = m.alpha
                        scaleX = m.scale
                        scaleY = m.scale
                    }
                }
            }
        }
    }
}

/** st-pop at linear time [t] in 0..1: scale 0.55 to 1.08 at 60 % then 1, a -12 degree turn gone by 60 %, fading in. */
internal class PopFrame(val scale: Float, val rotation: Float, val alpha: Float)

internal fun pop(t: Float): PopFrame {
    val e = SfMotion.easing
    return if (t < POP_PEAK) {
        val f = e.transform(t / POP_PEAK)
        PopFrame(lerp(0.55f, 1.08f, f), lerp(-12f, 0f, f), e.transform(t))
    } else {
        PopFrame(lerp(1.08f, 1f, e.transform((t - POP_PEAK) / (1 - POP_PEAK))), 0f, e.transform(t))
    }
}

/** st-grow at linear time [t] in 0..1: scale 0.42 to 1 and alpha 0 to 1, both with the board easing. */
internal class MorphFrame(val scale: Float, val alpha: Float)

internal fun morph(t: Float): MorphFrame {
    val f = SfMotion.easing.transform(t)
    return MorphFrame(lerp(0.42f, 1f, f), f)
}

/** st-drop at eased progress [p] in 0..1: [offsetDp] from -36 to 0 while the alpha goes 0 to 1. */
internal class DropFrame(val offsetDp: Float, val alpha: Float)

internal fun drop(p: Float) = DropFrame(-SfSizes.dropOffset.value * (1 - p), p)

/**
 * A bump (st-bump): scale 1 to 1.3 at half of [SfMotion.POP_MILLIS] and back to 1, each time [trigger] changes after the
 * first composition and [enabled] is true. Nothing under reduced motion. The scale is applied in the placement layer,
 * so a frame recomposes nothing.
 */
public fun Modifier.sfBump(trigger: Any?, enabled: Boolean): Modifier = this then SfBumpElement(trigger, enabled)

private data class SfBumpElement(val trigger: Any?, val enabled: Boolean) : ModifierNodeElement<SfBumpNode>() {
    override fun create() = SfBumpNode(trigger, enabled)
    override fun update(node: SfBumpNode) {
        val changed = node.trigger != trigger
        node.trigger = trigger
        node.enabled = enabled
        if (changed && enabled) node.bump()
    }
}

private class SfBumpNode(var trigger: Any?, var enabled: Boolean) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {
    private val scale = Animatable(1f)

    fun bump() {
        if (currentValueOf(LocalSfReducedMotion)) return
        coroutineScope.launch {
            scale.snapTo(1f)
            scale.animateTo(1f, bumpSpec())
        }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                scaleX = scale.value
                scaleY = scale.value
            }
        }
    }
}

/** st-bump's scale: 1 to 1.3 at half of [SfMotion.POP_MILLIS] and back to 1. */
internal fun bumpSpec(): AnimationSpec<Float> = keyframes {
    durationMillis = SfMotion.POP_MILLIS
    1.3f at SfMotion.POP_MILLIS / 2 using SfMotion.easing
    1f at SfMotion.POP_MILLIS using SfMotion.easing
}

internal fun lerp(a: Float, b: Float, f: Float) = a + (b - a) * f

private const val POP_PEAK = 0.6f

// Any visible part counts as on screen.
private const val MIN_VISIBLE = 0.01f

/** Whether motion is reduced here, for callers that build their own transitions, such as [sfFadeThrough]. */
@Composable
public fun sfReducedMotion(): Boolean = LocalSfReducedMotion.current

/**
 * A tab switch (J28, st-through): the old tab fades out in half of [SfMotion.STATE_CHANGE_MILLIS] while the new one
 * fades in from 98 % scale over all of it; nothing slides. [reduced] (pass [sfReducedMotion]) swaps at once.
 */
public fun sfFadeThrough(reduced: Boolean = false): ContentTransform =
    if (reduced) {
        EnterTransition.None togetherWith ExitTransition.None
    } else {
        val spec = tween<Float>(SfMotion.STATE_CHANGE_MILLIS, easing = SfMotion.easing)
        (fadeIn(spec) + scaleIn(spec, initialScale = FADE_THROUGH_SCALE)) togetherWith fadeOut(tween(SfMotion.STATE_CHANGE_MILLIS / 2))
    }

private const val FADE_THROUGH_SCALE = 0.98f

/**
 * A tile or row leaving after a confirmed delete (J29, st-out): when [exiting] turns true it shrinks to 0.85 and fades
 * out over [SfMotion.EXIT_MILLIS], then calls [onGone] once. Keep the item until then, then drop it, so the list or
 * grid's item animation closes the gap. Under reduced motion [onGone] is called at once. Phone only.
 */
public fun Modifier.sfExit(exiting: Boolean, onGone: () -> Unit): Modifier = this then SfExitElement(exiting, onGone)

private data class SfExitElement(val exiting: Boolean, val onGone: () -> Unit) : ModifierNodeElement<SfExitNode>() {
    override fun create() = SfExitNode(exiting, onGone)
    override fun update(node: SfExitNode) {
        node.onGone = onGone
        node.update(exiting)
    }
}

private class SfExitNode(var exiting: Boolean, var onGone: () -> Unit) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {
    private val progress = Animatable(0f)
    private var job: Job? = null

    override fun onAttach() {
        if (exiting) start()
    }

    fun update(now: Boolean) {
        val was = exiting
        exiting = now
        if (now && !was) start()
        if (!now && was) {
            job?.cancel()
            coroutineScope.launch { progress.snapTo(0f) }
        }
    }

    private fun start() {
        if (currentValueOf(LocalSfReducedMotion)) {
            onGone()
            return
        }
        job = coroutineScope.launch {
            progress.animateTo(1f, tween(SfMotion.EXIT_MILLIS, easing = SfMotion.easing))
            onGone()
        }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val p = progress.value
                scaleX = lerp(1f, EXIT_SCALE, p)
                scaleY = scaleX
                alpha = 1f - p
            }
        }
    }
}

private const val EXIT_SCALE = 0.85f
