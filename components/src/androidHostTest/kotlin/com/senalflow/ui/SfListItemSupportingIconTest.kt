package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.senalflow.ui.testing.captureStill
import com.senalflow.ui.tokens.SfSpacing
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** SfListItem supportingIcon: drawn before the supporting line, decorative, the line wraps beside it. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfListItemSupportingIconTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun sfListItem_supporting_icon() = captureStill("screenshots/sfListItem_supporting_icon.png") { SfTheme(false) { OnBg { IconRow() } } }
    @Test fun sfListItem_supporting_icon_dark() = captureStill("screenshots/sfListItem_supporting_icon_dark.png") { SfTheme(true) { OnBg { IconRow() } } }
    @Test fun sfListItem_supporting_icon_font200() = captureStill("screenshots/sfListItem_supporting_icon_font200.png") {
        SfTheme(false) { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.padding(SfSpacing.m).width(320.dp)) { FontScale2 { IconRow() } } } }
    }

    @Test fun merged_text_is_the_same_with_and_without_the_icon() {
        compose.setContent { SfTheme(false) { SfListItem("Ethan's tablet", Modifier.testTag("with"), supporting = LINE, supportingIcon = { PlayIcon20() }, onClick = {}); SfListItem("Ethan's tablet", Modifier.testTag("without"), supporting = LINE, onClick = {}) } }
        fun text(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }
        assertEquals(text("without"), text("with"))
    }

    // Showtrip's tablet rows go "Playing X" -> null -> "Playing X": text and icon fade, neither pops.
    @Test fun line_and_icon_fade_out_and_in_when_supporting_toggles() {
        var line by mutableStateOf<String?>(LINE)
        var iconComposed = false
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SfTheme(false) { SfListItem("Ethan's tablet", supporting = line, supportingIcon = { DisposableEffect(Unit) { iconComposed = true; onDispose { iconComposed = false; } } }) }
        }
        compose.mainClock.advanceTimeByFrame()
        assertTrue(iconComposed)
        compose.runOnUiThread { line = null }; compose.waitForIdle()
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText(LINE).assertExists()
        assertTrue("icon gone at once", iconComposed)
        compose.mainClock.advanceTimeBy(2000)
        compose.onNodeWithText(LINE).assertDoesNotExist()
        assertFalse("icon still there after the fade", iconComposed)
        compose.runOnUiThread { line = LINE }; compose.waitForIdle()
        compose.mainClock.advanceTimeByFrame(); compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText(LINE).assertExists()
        assertTrue("icon not fading in", iconComposed)
    }

    @Test fun icon_keeps_its_size_below_font_scale_1() {
        var side = 0
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 0.8f)) {
                SfTheme(false) { SfListItem("A", supporting = LINE, supportingIcon = { Box(Modifier.size(20.dp).onSizeChanged { side = it.height }) }) }
            }
        }
        compose.waitForIdle()
        assertEquals(with(compose.density) { 20.dp.roundToPx() }, side)
    }
}

private const val LINE = "Playing The Sea Explorers, then the long bedtime stories"

@Composable private fun PlayIcon20() = SfIconImage(SfIcon.Play, null, Modifier.size(20.dp))

@Composable private fun IconRow() = SfListItem("Ethan's tablet", supporting = LINE, leading = SfIcon.Tablet, supportingIcon = { PlayIcon20() })

@Composable
private fun FontScale2(content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f), content = content)
}

@Composable
private fun OnBg(content: @Composable () -> Unit) =
    Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.padding(SfSpacing.m)) { content() } }
