package com.senalflow.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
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

/** SfRadioRow: chosen, not chosen and not selectable, light, dark and 200 % font. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfRadioRowScreenshotTest {
    @Test fun light() = shot("sf_radio_row_light", dark = false, scaled = false)
    @Test fun dark() = shot("sf_radio_row_dark", dark = true, scaled = false)
    @Test fun font200() = shot("sf_radio_row_font200", dark = false, scaled = true)

    private fun shot(name: String, dark: Boolean, scaled: Boolean) = captureStill("screenshots/$name.png") {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides if (scaled) Density(d.density, fontScale = 2f) else d) {
            SfTheme(dark) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.padding(SfSpacing.m).width(if (scaled) 260.dp else 320.dp)) { RadioSample() }
                }
            }
        }
    }
}

@Composable
private fun RadioSample() = Column(Modifier.selectableGroup()) {
    SfRadioRow("Ethan's tablet", selected = true, onSelect = {}, supporting = "Online")
    SfRadioRow("Nate's tablet", selected = false, onSelect = {}, supporting = "Online")
    SfRadioRow("Mia's tablet", selected = false, onSelect = null, supporting = "Out of range")
}
