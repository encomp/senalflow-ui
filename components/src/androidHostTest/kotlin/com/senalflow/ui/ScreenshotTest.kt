package com.senalflow.ui

import androidx.core.graphics.Insets
import androidx.core.view.WindowInsetsCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.Color
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import org.junit.Rule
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

    @Test fun sfText_light() = capture("sfText_light") { SfTheme(false) { OnBackground { TextSample() } } }
    @Test fun sfText_dark() = capture("sfText_dark") { SfTheme(true) { OnBackground { TextSample() } } }

    @Test fun sfTextField_light() = capture("sfTextField_light") { SfTheme(false) { OnBackground { SfTextField("K7QPM", {}, "Code from your phone") } } }
    @Test fun sfTextField_dark() = capture("sfTextField_dark") { SfTheme(true) { OnBackground { SfTextField("K7QPM", {}, "Code from your phone") } } }
    @Test fun sfTextField_error() = capture("sfTextField_error") {
        SfTheme(false) { OnBackground { SfTextField("K7QPM", {}, "Code from your phone", error = "That code doesn't match.") } }
    }

    @Test fun sfListItem_light() = capture("sfListItem_light") { SfTheme(false) { OnBackground { ListSample() } } }
    @Test fun sfListItem_dark() = capture("sfListItem_dark") { SfTheme(true) { OnBackground { ListSample() } } }

    @Test fun sfStatusDot_light() = capture("sfStatusDot_light") { SfTheme(false) { OnBackground { SfStatusDot(true, contentDescription = "Online") } } }
    @Test fun sfStatusDot_dark() = capture("sfStatusDot_dark") { SfTheme(true) { OnBackground { SfStatusDot(true, contentDescription = "Online") } } }
    @Test fun sfStatusDot_offline() = capture("sfStatusDot_offline") { SfTheme(false) { OnBackground { SfStatusDot(false, contentDescription = "Offline") } } }

    @Test fun sfScreen_light() = capture("sfScreen_light") { SfTheme(false) { SfScreen(Modifier.size(200.dp, 120.dp)) { SfText("Screen") } } }
    @Test fun sfScreen_dark() = capture("sfScreen_dark") { SfTheme(true) { SfScreen(Modifier.size(200.dp, 120.dp)) { SfText("Screen") } } }

    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun sfScreen_with_insets() {
        compose.setContent {
            SfTheme(false) { SfScreen { Box(Modifier.fillMaxSize().background(Color(0x5500696B))) { SfText("Inside the insets") } } }
        }
        compose.runOnUiThread {
            val insets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, 96, 0, 0))
                .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, 72))
                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, 400))
                .setVisible(WindowInsetsCompat.Type.ime(), true)
                .build().toWindowInsets()!!
            compose.activity.findViewById<android.view.ViewGroup>(android.R.id.content).getChildAt(0).dispatchApplyWindowInsets(insets)
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/sfScreen_with_insets.png")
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

@Composable
private fun TextSample() = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfText("Tablets", style = SfTextStyle.Title)
    SfText("Playing The Sea Explorers")
    SfText("Online", style = SfTextStyle.Label)
    SfText("K7QPM-W3XRA", style = SfTextStyle.Mono)
}

@Composable
private fun ListSample() = Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
    SfListItem("Ethan's tablet", supporting = "Playing The Sea Explorers", trailing = { SfStatusDot(true, contentDescription = "Online") }, onClick = {})
    SfListItem("Nate's tablet", supporting = "Seen 2 min ago", trailing = { SfStatusDot(false, contentDescription = "Offline") })
}
