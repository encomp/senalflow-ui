package com.senalflow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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

/** The saved tile badge (AlreadySaved A1), the action-less snackbar and the check row's trailing slot, light, dark and 200 % font. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfStateSlotsScreenshotTest {
    @Test fun saved_tile_light() = shot("sfMediaTile_saved_light", dark = false) { SavedTileSample() }
    @Test fun saved_tile_dark() = shot("sfMediaTile_saved_dark", dark = true) { SavedTileSample() }
    @Test fun saved_tile_font200() = shot("sfMediaTile_saved_font200", dark = false, scaled = true) { SavedTileSample() }

    @Test fun snackbar_no_action_light() = shot("sfSnackbar_no_action_light", dark = false) { QuietSnackSample() }
    @Test fun snackbar_no_action_dark() = shot("sfSnackbar_no_action_dark", dark = true) { QuietSnackSample() }

    @Test fun check_row_trailing_light() = shot("sfCheckRow_trailing_light", dark = false) { TrailingRowSample() }
    @Test fun check_row_trailing_dark() = shot("sfCheckRow_trailing_dark", dark = true) { TrailingRowSample() }
    @Test fun check_row_trailing_font200() = shot("sfCheckRow_trailing_font200", dark = false, scaled = true) { TrailingRowSample() }

    private fun shot(name: String, dark: Boolean, scaled: Boolean = false, content: @Composable () -> Unit) =
        captureStill("screenshots/$name.png") {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides if (scaled) Density(d.density, fontScale = 2f) else d) {
                SfTheme(dark) {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Box(Modifier.padding(SfSpacing.m).width(if (scaled) 260.dp else 360.dp)) { content() }
                    }
                }
            }
        }
}

/** On a card, as on the board: the badge's ring is the card's colour. The default tile and a smaller one. */
@Composable
private fun SavedTileSample() = SfCard {
    Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.l)) {
        SfMediaTile(badge = null, saved = true)
        SfMediaTile(badge = null, Modifier.size(64.dp, 36.dp), saved = true)
    }
}

@Composable
private fun QuietSnackSample() = SfSnackbar("Added to Mia's trip", onTimeout = {}, holdMillis = null)

@Composable
private fun TrailingRowSample() = SfCard {
    SfCheckRow("Ethan's tablet", true, {}, supporting = "Needs internet · in the trip plan", trailing = { SfChip("In the trip") })
    SfCheckRow("Nate's tablet", false, {}, supporting = "Can play")
}
