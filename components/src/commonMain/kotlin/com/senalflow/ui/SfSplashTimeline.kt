package com.senalflow.ui

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import com.senalflow.ui.tokens.SfMotion

/** Full plays once, on the first open after install; Short on every later cold start. */
public enum class SfSplashLength(
    internal val landAt: Int,
    internal val handoffAt: Int,
) {
    Full(landAt = POP_MILLIS + TRAVEL_MILLIS, handoffAt = 2100),
    Short(landAt = SHORT_IN_MILLIS, handoffAt = 480),
}

private const val POP_MILLIS = 250
private const val TRAVEL_MILLIS = 1000
private const val SHORT_IN_MILLIS = 200
private const val LAND_MILLIS = 340
private const val RING_MILLIS = 650
private const val NOD_DELAY = 40
private const val NOD_MILLIS = 320
private const val LETTERS_DELAY = 60
private const val LETTER_SPACING_MILLIS = 30
internal const val HANDOFF_MILLIS: Int = 520
internal const val FLY_MILLIS: Int = 480
private const val REDUCED_FADE_AT = 1000
private const val TAIL_ALPHA = 0.28f
private const val LAND_PEAK = 1.28f
private const val NOD_PEAK = 1.04f

/** When the splash of [length] is over, in milliseconds. Reduced motion is one fade for both. */
public fun sfSplashEnd(length: SfSplashLength, reduced: Boolean): Int =
    if (reduced) REDUCED_FADE_AT + SfMotion.STATE_CHANGE_MILLIS else length.handoffAt + HANDOFF_MILLIS

/** A tap skips to here: the start of the hand-off, or of reduced motion's fade; never backwards. */
internal fun sfSplashSkipTo(length: SfSplashLength, reduced: Boolean): Int = if (reduced) REDUCED_FADE_AT else length.handoffAt

/**
 * The splash at [millis] since it started: every value the drawing needs, so a test can check any moment and a
 * screenshot can stop on one. [letters] is the name's length.
 */
public fun sfSplashFrame(millis: Int, length: SfSplashLength, reduced: Boolean, letters: Int): SfSplashFrame =
    SfSplashFrame(millis, length, reduced, letters)

public class SfSplashFrame internal constructor(
    private val t: Int,
    private val length: SfSplashLength,
    private val reduced: Boolean,
    private val letters: Int,
) {
    private val full = length == SfSplashLength.Full && !reduced
    private val short = length == SfSplashLength.Short && !reduced
    private val land = length.landAt

    /** The travelling dot's size, 0 to 1 of its radius: it springs in at the far end of the route (Full only). */
    public val dotRadiusScale: Float = if (full) SfMotion.spring.transform(fraction(t, 0, POP_MILLIS)) else 1f

    /** How far along the route home the dot is, and how much of the line is drawn behind it. */
    public val travel: Float = if (full) FastOutSlowInEasing.transform(fraction(t, POP_MILLIS, TRAVEL_MILLIS)) else 1f

    /** The dot is on its way (drawn at its route position) until it lands. */
    public val travelling: Boolean = full && t < land

    /** The dot sits home: from the landing on, and all through Short and reduced motion. */
    public val home: Boolean = !full || t >= land

    /** The Short version's fade-in of the mark and the name; 1 otherwise. */
    public val markAlpha: Float = if (short) SfMotion.easing.transform(fraction(t, 0, SHORT_IN_MILLIS)) else 1f

    public val tailAlpha: Float = if (!travelling || t < POP_MILLIS) 0f else {
        val p = fraction(t, POP_MILLIS, TRAVEL_MILLIS)
        TAIL_ALPHA * when {
            p < 0.1f -> p / 0.1f
            p > 0.85f -> (1f - p) / 0.15f
            else -> 1f
        }
    }

    /** The landing bounce: 1 to 1.28 and back, settling with a soft overshoot. */
    public val homeScale: Float = if (reduced) 1f else peak(t, land, LAND_MILLIS, LAND_PEAK, SfMotion.spring)

    /** The mark's small nod as the dot lands. */
    public val nod: Float = if (reduced) 1f else peak(t, land + NOD_DELAY, NOD_MILLIS, NOD_PEAK, SfMotion.easing)

    /** One outline ring leaving the landing: it grows to 3x the dot while it fades. */
    public val ringScale: Float = 1f + 2f * SfMotion.easing.transform(fraction(t, land, RING_MILLIS))
    public val ringAlpha: Float = if (reduced || t < land || t >= land + RING_MILLIS) 0f
    else 0.8f * (1f - SfMotion.easing.transform(fraction(t, land, RING_MILLIS)))

    /** 0 before the hand-off, 1 when the splash is gone; the drawing eases it its own way (fly or iris). */
    public val handoff: Float = if (reduced) 0f else fraction(t, length.handoffAt, HANDOFF_MILLIS)

    /** Reduced motion's one fade of the whole splash; 1 otherwise. */
    public val fade: Float = if (reduced) 1f - fraction(t, REDUCED_FADE_AT, SfMotion.STATE_CHANGE_MILLIS) else 1f

    /** Full: letter [i] fades in as it rises (Arrive), 30 ms after the one before. Short: the name fades with the mark. */
    public fun letterAlpha(i: Int): Float = if (full) letterProgress(i) else markAlpha

    /** How much of its rise letter [i] still has to go: 1 below, 0 in place. Only Full rises. */
    public fun letterRise(i: Int): Float = if (full) 1f - letterProgress(i) else 0f

    private fun letterProgress(i: Int) = SfMotion.easing.transform(
        fraction(t, land + LETTERS_DELAY + LETTER_SPACING_MILLIS * i.coerceIn(0, letters), SfMotion.ARRIVE_MILLIS),
    )
}

private fun fraction(t: Int, start: Int, length: Int) = ((t - start).toFloat() / length).coerceIn(0f, 1f)

/** 1, up to [top] at 45 % of [length] with no overshoot (so it never passes [top]), back to 1 with [settle], which may dip under 1. */
private fun peak(t: Int, start: Int, length: Int, top: Float, settle: Easing): Float {
    if (t < start || t >= start + length) return 1f
    val p = fraction(t, start, length)
    return if (p < 0.45f) 1f + (top - 1f) * SfMotion.easing.transform(p / 0.45f)
    else top - (top - 1f) * settle.transform((p - 0.45f) / 0.55f)
}
