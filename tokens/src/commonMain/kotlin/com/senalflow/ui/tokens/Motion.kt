package com.senalflow.ui.tokens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween

/**
 * Durations and looping effects from the wireframes. One-shot transitions come from the
 * Material MotionScheme passed to SfTheme; loops are only for live status.
 */
public object SfMotion {
    /** The one easing the boards use, cubic-bezier(0.2, 0, 0, 1). */
    public val easing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    public const val PRESS_MILLIS: Int = 160
    public const val STATE_CHANGE_MILLIS: Int = 300
    public const val STATE_CHANGE_LONG_MILLIS: Int = 500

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
        infiniteRepeatable(tween(1400, easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)), RepeatMode.Reverse)

    public const val HALO_MILLIS: Int = 2400
    public const val HALO_SPACING_MILLIS: Int = 1200

    /** A halo ring leaving the play button while playing (scale 1 to 1.4, fading 0.6 to 0); two rings, [HALO_SPACING_MILLIS] apart. */
    public fun halo(index: Int): InfiniteRepeatableSpec<Float> = infiniteRepeatable(
        animation = tween(HALO_MILLIS, easing = easing),
        initialStartOffset = StartOffset(index * HALO_SPACING_MILLIS),
    )

    /** The scan line over the pairing QR: top to bottom and back in 2.8 s, CSS ease-in-out. */
    public val scan: InfiniteRepeatableSpec<Float> =
        infiniteRepeatable(tween(1400, easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)), RepeatMode.Reverse)

    /** A wrong entry shakes sideways once. */
    public const val SHAKE_MILLIS: Int = 420

    /** Something new popping in (st-pop): scale 0.55 to 1.08 to 1 with a small turn. */
    public const val POP_MILLIS: Int = 420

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
