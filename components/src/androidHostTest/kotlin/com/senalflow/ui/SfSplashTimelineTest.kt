package com.senalflow.ui

import com.senalflow.ui.SfSplashLength.Full
import com.senalflow.ui.SfSplashLength.Short
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Plain JVM checks; they sit with the host tests because the module has no common test source set.
class SfSplashTimelineTest {
    private fun at(ms: Int, length: SfSplashLength = Full, reduced: Boolean = false) = sfSplashFrame(ms, length, reduced, letters = 8)

    @Test fun full_pops_in_from_nothing_at_the_tip() {
        assertEquals(0f, at(0).dotRadiusScale, 0f)
        assertEquals(0f, at(0).travel, 0f)
        assertTrue(at(250).dotRadiusScale > 0.96f)
    }

    @Test fun full_half_way_the_dot_is_on_the_route_with_its_tail() {
        val f = at(750)
        assertTrue(f.travel > 0f && f.travel < 1f)
        assertTrue(f.travelling)
        assertTrue(f.tailAlpha > 0f)
    }

    @Test fun full_at_landing_the_line_is_whole_and_the_home_dot_takes_over() {
        val f = at(1250)
        assertEquals(1f, f.travel, 0f)
        assertFalse(f.travelling)
        assertTrue(f.home)
        assertEquals(0f, f.tailAlpha, 0f)
        assertEquals(1.28f, at(1250 + 153).homeScale, 0.01f)
    }

    @Test fun full_one_ring_leaves_the_landing() {
        assertEquals(0f, at(1249).ringAlpha, 0f)
        assertTrue(at(1300).ringAlpha > 0f)
        assertEquals(0f, at(1250 + 650).ringAlpha, 0f)
    }

    @Test fun full_name_rises_letter_by_letter_and_is_whole_before_the_handoff() {
        assertEquals(0f, at(1309).letterAlpha(0), 0f)
        assertTrue(at(1400).letterAlpha(0) > at(1400).letterAlpha(3))
        for (i in 0 until 8) assertEquals(1f, at(2100).letterAlpha(i), 0f)
        assertEquals(0f, at(2100).letterRise(7), 0f)
    }

    @Test fun full_hands_off_at_2100_and_ends_at_2620() {
        assertEquals(0f, at(2099).handoff, 0f)
        assertTrue(at(2300).handoff in 0.01f..0.99f)
        assertEquals(1f, at(2620).handoff, 0f)
        assertEquals(2620, sfSplashEnd(Full, reduced = false))
    }

    @Test fun short_fades_in_without_travel() {
        val start = at(0, Short)
        assertEquals(0f, start.markAlpha, 0f)
        assertEquals(1f, start.travel, 0f)
        assertTrue(start.home)
        assertFalse(start.travelling)
        assertEquals(1f, at(200, Short).markAlpha, 0f)
        assertEquals(1f, at(0).markAlpha, 0f) // the full version draws itself in instead
    }

    @Test fun short_lands_at_200() {
        assertEquals(0f, at(199, Short).ringAlpha, 0f)
        assertEquals(1.28f, at(200 + 153, Short).homeScale, 0.01f)
        assertTrue(at(240 + 144, Short).nod > 1.03f)
    }

    @Test fun short_hands_off_at_480_and_ends_at_1000() {
        assertEquals(0f, at(479, Short).handoff, 0f)
        assertEquals(1f, at(1000, Short).handoff, 0f)
        assertEquals(1000, sfSplashEnd(Short, reduced = false))
    }

    @Test fun short_letters_fade_without_rising() {
        for (ms in 0..1000 step 20) {
            val f = at(ms, Short)
            assertEquals(0f, f.letterRise(7), 0f)
            assertEquals(f.markAlpha, f.letterAlpha(7), 0f)
        }
    }

    @Test fun nothing_grows_past_1_3() {
        for (length in SfSplashLength.entries) for (ms in 0..sfSplashEnd(length, false)) {
            val f = at(ms, length)
            val biggest = maxOf(f.homeScale, f.nod, f.dotRadiusScale)
            assertTrue("$length $ms $biggest", biggest <= 1.3f)
        }
    }

    @Test fun reduced_is_drawn_then_one_fade_for_both_lengths() {
        for (length in SfSplashLength.entries) {
            val start = at(0, length, reduced = true)
            assertEquals(1f, start.travel, 0f)
            assertEquals(1f, start.markAlpha, 0f)
            assertEquals(1f, start.homeScale, 0f)
            assertEquals(1f, start.letterAlpha(7), 0f)
            assertEquals(0f, start.ringAlpha, 0f)
            assertEquals(1f, at(999, length, reduced = true).fade, 0f)
            assertEquals(0f, at(1300, length, reduced = true).fade, 0f)
            assertEquals(0f, at(1300, length, reduced = true).handoff, 0f)
            assertEquals(1300, sfSplashEnd(length, reduced = true))
        }
    }

    @Test fun a_slow_frame_moves_the_splash_at_most_50_ms() {
        assertEquals(116, sfSplashAdvance(100, 16))
        assertEquals(150, sfSplashAdvance(100, 900))
    }
}
