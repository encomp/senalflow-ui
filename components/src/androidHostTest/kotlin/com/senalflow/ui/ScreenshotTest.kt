package com.senalflow.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.takahirom.roborazzi.captureRoboImage
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class ScreenshotTest {

    @Test
    fun sfButton_light() = capture("sfButton_light") {
        SfTheme(darkTheme = false) { OnBackground { SfButton("Play", {}) } }
    }

    @Test
    fun sfButton_dark() = capture("sfButton_dark") {
        SfTheme(darkTheme = true) { OnBackground { SfButton("Play", {}) } }
    }

    @Test
    fun sfButton_disabled() = capture("sfButton_disabled") {
        SfTheme(darkTheme = false) { OnBackground { SfButton("Play", {}, enabled = false) } }
    }

    private fun capture(name: String, content: @Composable () -> Unit) =
        captureRoboImage("screenshots/$name.png", content = content)
}

// Tests may use Material directly; this only paints the theme background behind the component.
@Composable
private fun OnBackground(content: @Composable () -> Unit) =
    Surface(color = MaterialTheme.colorScheme.background) {
        Box(Modifier.padding(SfSpacing.m)) { content() }
    }
