package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfFocusHandoffSemanticsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private lateinit var handoff: SfFocusHandoff
    private val noFocusStop = SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused)

    @Test fun moves_input_focus_to_key_keyboard() = movesTo(InputMode.Keyboard)
    @Test fun moves_input_focus_to_key_touch() = movesTo(InputMode.Touch)

    @Test fun no_stray_focus_stop() {
        show()
        compose.onNodeWithText("Rows").assert(noFocusStop)
        compose.runOnIdle { handoff.moveTo("h") }
        compose.onNodeWithText("Rows").assertIsFocused()
        compose.runOnIdle { handoff.moveTo("a") }
        compose.onNodeWithText("a").assertIsFocused()
        compose.onNodeWithText("Rows").assert(noFocusStop)
    }

    @Test fun missing_key_does_nothing() {
        show()
        compose.runOnIdle { handoff.moveTo("zz") }
        compose.waitForIdle()
        compose.onAllNodes(isFocused()).assertCountEquals(0)
    }

    @Test fun last_move_wins() {
        show()
        compose.runOnIdle { handoff.moveTo("a"); handoff.moveTo("c") }
        compose.onNodeWithText("c").assertIsFocused()
        compose.onNodeWithText("a").assert(noFocusStop)
    }

    // A screen's first frame asks for a target in a lazy list (Trip's heading on wide screens). Robolectric composes the item
    // before the handoff runs, so the one-frame wait for a late target is checked on the emulator (Trip, wide).
    @Test fun focuses_target_in_lazy_list() {
        compose.setContent {
            SfTheme(false) {
                handoff = rememberSfFocusHandoff()
                LaunchedEffect(Unit) { handoff.moveTo("late") }
                LazyColumn { item { SfText("late", Modifier.sfFocusHandoff(handoff, "late")) } }
            }
        }
        compose.onNodeWithText("late").assertIsFocused()
    }

    // Trip's wide heading: the parent creates the modifier (the key is known at once) but the lazy item is composed at the
    // layout of the same frame the handoff first asks, so only a retry a frame later finds it.
    @Test fun retries_a_frame_later_when_target_not_attached() {
        compose.setContent {
            SfTheme(false) {
                handoff = rememberSfFocusHandoff()
                val mod = Modifier.sfFocusHandoff(handoff, "late")
                var attached by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { handoff.moveTo("late"); attached = true }
                LazyColumn { if (attached) item { SfText("late", mod) } }
            }
        }
        compose.onNodeWithText("late").assertIsFocused()
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun movesTo(mode: InputMode) {
        lateinit var input: androidx.compose.ui.input.InputModeManager
        compose.setContent {
            input = LocalInputModeManager.current
            SfTheme(false) { handoff = rememberSfFocusHandoff(); HandoffSample(handoff, listOf("a", "b", "c")) }
        }
        compose.waitForIdle()
        if (mode == InputMode.Touch) compose.touchMode() else compose.runOnIdle { input.requestInputMode(mode) }
        compose.waitForIdle()
        assertEquals(mode, input.inputMode)
        compose.runOnIdle { handoff.moveTo("b") }
        compose.onNodeWithText("b").assertIsFocused()
    }

    private fun show() {
        compose.setContent { SfTheme(false) { handoff = rememberSfFocusHandoff(); HandoffSample(handoff, listOf("a", "b", "c")) } }
        compose.waitForIdle()
    }
}
