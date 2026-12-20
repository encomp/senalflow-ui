package com.senalflow.ui.tokens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween

/**
 * Durations and looping effects from the wireframes. One-shot transitions come from the
 * Material MotionScheme passed to SfTheme; loops are only for live status.
 */
public object SfMotion {
    /** The one easing the boards use, cubic-bezier(0.2, 0, 0, 1). */
    public val easing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** CSS ease-in-out, cubic-bezier(0.42, 0, 0.58, 1): the easing of every looping effect. */
    public val loopEasing: Easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

    /** A soft overshoot, cubic-bezier(0.34, 1.56, 0.64, 1): a dot popping in or settling after a bounce. */
    public val spring: Easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

    public const val PRESS_MILLIS: Int = 160
    public const val STATE_CHANGE_MILLIS: Int = 300
    public const val STATE_CHANGE_LONG_MILLIS: Int = 500

    /** Items arriving on a screen rise and fade in over this long (spec 7). */
    public const val ARRIVE_MILLIS: Int = 360

    /** The success change of a central object (st-grow): grows from 0.42 to full while fading in. */
    public const val MORPH_MILLIS: Int = 700

    public const val LINK_DOT_MILLIS: Int = 1800
    public const val LINK_DOT_SPACING_MILLIS: Int = 600

    /** A dot travelling phone to tablet; the dots of one link are [LINK_DOT_SPACING_MILLIS] apart. */
    public fun linkDot(index: Int): InfiniteRepeatableSpec<Float> = infiniteRepeatable(
        animation = tween(LINK_DOT_MILLIS, easing = FastOutSlowInEasing),
        initialStartOffset = StartOffset(index * LINK_DOT_SPACING_MILLIS),
    )

    /** Online-dot ping: scale 1 to 2.8 while fading 0.55 to 0. */
    public val ping: InfiniteRepeatableSpec<Float> = infiniteRepeatable(tween(2200, easing = easing))

    /** Idle breathing of the play button: 2.8 s there and back, CSS ease-in-out. */
    public val breathe: InfiniteRepeatableSpec<Float> =
        infiniteRepeatable(tween(1400, easing = loopEasing), RepeatMode.Reverse)

    /** A steady loop (playing, linked) rests after this long without a touch or a change; waiting loops never do (07-motion). */
    public const val SETTLE_MILLIS: Int = 20_000

    public const val HALO_MILLIS: Int = 2400
    public const val HALO_SPACING_MILLIS: Int = 1200

    /** A halo ring leaving the play button while playing (scale 1 to 1.4, fading 0.6 to 0); two rings, [HALO_SPACING_MILLIS] apart. */
    public fun halo(index: Int): InfiniteRepeatableSpec<Float> = infiniteRepeatable(
        animation = tween(HALO_MILLIS, easing = easing),
        initialStartOffset = StartOffset(index * HALO_SPACING_MILLIS),
    )

    /** One cycle of an equalizer bar (st-eq): 0.3 to full height and back in 0.9 s, CSS ease-in-out. */
    public const val LEVEL_BAR_MILLIS: Int = 900

    /**
     * Equalizer bar [index] of four (st-eq): the board starts them 0, 0.3, 0.6 and 0.15 s into the cycle, so they
     * never move together.
     */
    public fun levelBar(index: Int): InfiniteRepeatableSpec<Float> = infiniteRepeatable(
        animation = tween(LEVEL_BAR_MILLIS / 2, easing = loopEasing),
        repeatMode = RepeatMode.Reverse,
        initialStartOffset = StartOffset(LEVEL_BAR_PHASES[index % LEVEL_BAR_PHASES.size], StartOffsetType.FastForward),
    )

    private val LEVEL_BAR_PHASES = intArrayOf(0, 300, 600, 150)

    /** The scan line over the pairing QR: top to bottom and back in 2.8 s, CSS ease-in-out. */
    public val scan: InfiniteRepeatableSpec<Float> =
        infiniteRepeatable(tween(1400, easing = loopEasing), RepeatMode.Reverse)

    /** A wrong entry shakes sideways once. */
    public const val SHAKE_MILLIS: Int = 420

    /** Something new popping in (st-pop): scale 0.55 to 1.08 to 1 with a small turn. */
    public const val POP_MILLIS: Int = 420

    /**
     * A tile or row leaving after a confirmed delete (st-out): it shrinks to 0.85 while fading out. Phone only (J29):
     * faster than the tablet's 300 ms floor, so never use it on a tablet screen.
     */
    public const val EXIT_MILLIS: Int = 260

    /** How long the Undo snackbar stays, unless the user's accessibility timeout asks for longer. */
    public const val UNDO_MILLIS: Int = 4000

    /** A bottom sheet rises over this long (spec 7: 400 ms). */
    public const val SHEET_MILLIS: Int = 400

    /** Something dropping in from above (st-drop) takes this long. */
    public const val DROP_MILLIS: Int = 480

    /**
     * The download hint's arrow (J22): rests, then moves down by 1 (a multiple of 4 dp) in 300 ms, up past rest by 0.25
     * in 300 ms and back, so nothing moves faster than 300 ms.
     */
    public val bob: InfiniteRepeatableSpec<Float> = infiniteRepeatable(
        keyframes {
            durationMillis = 3000
            0f at 0
            0f at 2100
            1f at 2400
            -0.25f at 2700
            0f at 3000
        },
    )

    // Declared before blink and twitch: their keyframes {} builders run at init.
    private val CSS_EASE: Easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

    /**
     * A character's idle blink: open for most of 4.2 s, then closes and reopens in about 0.29 s. Rest 0, closed 1; the
     * caller maps 1 to eyes scaleY 0.1. Each segment eases with CSS `ease`.
     */
    public val blink: InfiniteRepeatableSpec<Float> = infiniteRepeatable(
        keyframes {
            durationMillis = 4200
            0f at 0 using CSS_EASE
            0f at 3906 using CSS_EASE
            1f at 4032 using CSS_EASE
            0f at 4200
        },
    )

    /**
     * A character's occasional ear twitch: still for most of 5.6 s, then flicks to a peak and recoils past rest.
     * Rest 0, peak 1 = 12 degrees, recoil -1/3. Each segment eases with CSS `ease`.
     */
    public val twitch: InfiniteRepeatableSpec<Float> = infiniteRepeatable(
        keyframes {
            durationMillis = 5600
            0f at 0 using CSS_EASE
            0f at 4928 using CSS_EASE
            1f at 5152 using CSS_EASE
            (-1f / 3f) at 5376 using CSS_EASE
            0f at 5600
        },
    )

    /** Items entering one after another (Main board rows) start this far apart, the first after [ENTER_FIRST_MILLIS]. */
    public const val ENTER_STAGGER_MILLIS: Int = 80

    /** The first item after the lead one (Main board: the link card at 0, rows from 120 ms) waits this long. */
    public const val ENTER_FIRST_MILLIS: Int = 120

    /** A check drawing itself (st-draw), after [CHECK_DRAW_DELAY_MILLIS]. */
    public const val CHECK_DRAW_MILLIS: Int = 420
    public const val CHECK_DRAW_DELAY_MILLIS: Int = 120

    /** The whole success burst (AgentSetup board): ring, pop, check and confetti. */
    public const val SUCCESS_MILLIS: Int = 1220

    /** How long a success screen stays before the app moves on by itself. */
    public const val SUCCESS_HOLD_MILLIS: Int = 2500

    /** Playback progress moves linearly with time. */
    public val progressEasing: Easing = LinearEasing
}
