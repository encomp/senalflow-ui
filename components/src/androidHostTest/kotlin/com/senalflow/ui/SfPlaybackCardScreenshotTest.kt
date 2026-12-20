package com.senalflow.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.senalflow.ui.testing.captureStill
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The playback card's board states (CardsSkips, CardsStates, CardsTogether), light and dark, and 200 % font. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfPlaybackCardScreenshotTest {
    @Test fun ready_light() = shot("ready_light", dark = false) { PlaybackSample() }
    @Test fun ready_dark() = shot("ready_dark", dark = true) { PlaybackSample() }
    @Test fun waiting_light() = shot("waiting_light", dark = false) { PlaybackSample(PAUSING) }
    @Test fun waiting_dark() = shot("waiting_dark", dark = true) { PlaybackSample(PAUSING) }
    @Test fun confirmed_light() = shot("confirmed_light", dark = false) { PlaybackSample(PAUSED, playing = false) }
    @Test fun confirmed_dark() = shot("confirmed_dark", dark = true) { PlaybackSample(PAUSED, playing = false) }
    @Test fun problem_light() = shot("problem_light", dark = false) { PlaybackSample(OUT_OF_REACH) }
    @Test fun problem_dark() = shot("problem_dark", dark = true) { PlaybackSample(OUT_OF_REACH) }
    @Test fun group_light() = shot("group_light", dark = false) { PlaybackSample(group = listOf("E", "N"), skips = false) }
    @Test fun group_dark() = shot("group_dark", dark = true) { PlaybackSample(group = listOf("E", "N"), skips = false) }
    @Test fun badge_light() = shot("badge_light", dark = false) { PlaybackSample(badge = "Active") }
    @Test fun badge_dark() = shot("badge_dark", dark = true) { PlaybackSample(badge = "Active") }
    @Test fun badge_fontScale2() = shot("badge_fontScale2", dark = false) { Scaled { PlaybackSample(badge = "Active", modifier = Modifier) } }
    @Test fun no_timeline_light() = shot("no_timeline_light", dark = false) { PlaybackSample(timeline = false, skips = false) }
    @Test fun no_timeline_dark() = shot("no_timeline_dark", dark = true) { PlaybackSample(timeline = false, skips = false) }
    @Test fun ready_fontScale2() = shot("ready_fontScale2", dark = false) { Scaled { PlaybackSample(modifier = Modifier) } }
    @Test fun problem_fontScale2() =
        shot("problem_fontScale2", dark = false) { Scaled { PlaybackSample(OUT_OF_REACH, modifier = Modifier) } }

    private fun shot(name: String, dark: Boolean, content: @Composable () -> Unit) =
        captureStill("screenshots/sfPlaybackCard_$name.png") {
            SfTheme(dark) {
                Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.padding(SfSpacing.m)) { content() } }
            }
        }
}

@Composable
private fun Scaled(content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f)) {
        Box(Modifier.width(320.dp)) { content() }
    }
}
