package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The handoff sample after row "b" left in keyboard mode: the focus is on "c". */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfFocusHandoffScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun sfFocusHandoff_light() = shot(dark = false)
    @Test fun sfFocusHandoff_dark() = shot(dark = true)

    @OptIn(ExperimentalComposeUiApi::class)
    private fun shot(dark: Boolean) {
        lateinit var handoff: SfFocusHandoff
        lateinit var input: InputModeManager
        var rows by mutableStateOf(listOf("a", "b", "c"))
        compose.setContent {
            input = LocalInputModeManager.current
            SfTheme(dark, reducedMotion = true) {
                handoff = rememberSfFocusHandoff()
                Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.padding(SfSpacing.m)) { HandoffSample(handoff, rows) } }
            }
        }
        compose.runOnIdle { input.requestInputMode(InputMode.Keyboard) }
        compose.runOnIdle { rows = listOf("a", "c"); handoff.moveTo("c") }
        compose.onNodeWithText("c").assertIsFocused()
        // The golden pins layout only: the handoff draws no focus ring (as exitFocus today); the line above pins the focus.
        compose.onRoot().captureRoboImage("screenshots/sfFocusHandoff_${if (dark) "dark" else "light"}.png")
    }
}
