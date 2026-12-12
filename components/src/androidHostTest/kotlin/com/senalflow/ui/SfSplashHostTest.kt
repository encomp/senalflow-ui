package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfSplashHostTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private var taps = 0
    private var done = 0

    @Before fun freshProcess() = resetSplashPlayedInProcess()

    @Composable
    private fun App(play: Boolean, memory: SfSplashMemory) = SfSplashHost(sampleStyle(), play, memory, onDone = { done++ }) {
        SfText("app", Modifier.fillMaxSize().clickable { taps++ })
    }

    private fun show(play: Boolean = true, memory: SfSplashMemory = FakeSplashMemory(), reduced: Boolean = false) {
        compose.mainClock.autoAdvance = false
        compose.setContent { SfTheme(darkTheme = false, reducedMotion = reduced) { App(play, memory) } }
    }

    private fun tap() = compose.onNodeWithText("app", useUnmergedTree = true).performClick()

    @Test fun first_open_plays_full_and_marks_it() {
        val memory = FakeSplashMemory()
        show(memory = memory)
        compose.mainClock.advanceTimeByFrame()
        assertTrue(memory.fullPlayed())
        compose.mainClock.advanceTimeBy(2000)
        assertEquals(0, done)
        compose.mainClock.advanceTimeBy(700)
        tap()
        assertEquals(1, taps)
    }

    @Test fun later_opens_play_short() {
        show(memory = FakeSplashMemory(played = true))
        compose.mainClock.advanceTimeBy(900)
        assertEquals(0, done)
        compose.mainClock.advanceTimeBy(200)
        assertEquals(1, done)
    }

    @Test fun no_splash_when_play_is_false() {
        show(play = false)
        compose.mainClock.advanceTimeByFrame()
        tap()
        assertEquals(1, taps)
        assertEquals(1, done)
    }

    @Test fun a_tap_skips_to_the_handoff_and_never_reaches_the_screen() {
        show()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithTag(SPLASH_TAG).performClick()
        assertEquals(0, taps)
        compose.mainClock.advanceTimeBy(600) // the 520 ms hand-off, not the 2.1 s left
        assertEquals(1, done)
        tap()
        assertEquals(1, taps)
    }

    @Test fun content_knows_while_the_splash_shows() {
        var showing: Boolean? = null
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(darkTheme = false, reducedMotion = false) {
                SfSplashHost(sampleStyle(), play = true, FakeSplashMemory(played = true), onDone = {}) { showing = LocalSfSplashShowing.current }
            }
        }
        compose.mainClock.advanceTimeBy(100)
        assertEquals(true, showing)
        compose.mainClock.advanceTimeBy(1200)
        assertEquals(false, showing)
    }

    @Test fun on_done_waits_for_the_end() {
        show()
        compose.mainClock.advanceTimeBy(2600)
        assertEquals(0, done)
        compose.mainClock.advanceTimeBy(100)
        assertEquals(1, done)
    }

    @Test fun no_second_splash_in_the_same_process() {
        val memory = FakeSplashMemory()
        var second by mutableStateOf(false)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(darkTheme = false, reducedMotion = false) {
                // A second host, as a new activity in the same process would build.
                key(second) { App(play = true, memory = memory) }
            }
        }
        compose.mainClock.advanceTimeBy(2700)
        assertEquals(1, done)
        second = true
        compose.mainClock.advanceTimeBy(100)
        compose.onNodeWithTag(SPLASH_TAG).assertDoesNotExist()
        compose.mainClock.advanceTimeByFrame()
        assertEquals(2, done)
    }

    @Test fun rotation_keeps_it_from_replaying() {
        val memory = FakeSplashMemory()
        var restored: Map<String, List<Any?>>? by mutableStateOf(null)
        val first = SaveableStateRegistry(null) { true }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(darkTheme = false, reducedMotion = false) {
                // The second registry stands in for the activity rebuilt after a rotation, with what the first saved.
                val registry = restored?.let { remember(it) { SaveableStateRegistry(it) { true } } } ?: first
                key(registry) { CompositionLocalProvider(LocalSaveableStateRegistry provides registry) { App(play = true, memory = memory) } }
            }
        }
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithTag(SPLASH_TAG).assertExists()
        restored = first.performSave()
        compose.mainClock.advanceTimeBy(100)
        compose.onNodeWithTag(SPLASH_TAG).assertDoesNotExist()
        assertEquals(1, done)
    }

    @Test fun reduced_motion_ends_at_1300() {
        show(reduced = true)
        compose.mainClock.advanceTimeBy(1200)
        assertEquals(0, done)
        compose.mainClock.advanceTimeBy(150)
        tap()
        assertEquals(1, taps)
    }
}
