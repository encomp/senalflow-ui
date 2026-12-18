package com.senalflow.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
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

/** SfExpandHeader: collapsed and expanded in light, expanded in dark, and at 200 % font. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfExpandHeaderScreenshotTest {
    @Test fun sfExpandHeader_collapsed() = shot("sf_expand_header_collapsed", expanded = false)
    @Test fun sfExpandHeader_expanded() = shot("sf_expand_header_expanded", expanded = true)
    @Test fun sfExpandHeader_dark() = shot("sf_expand_header_dark", expanded = true, dark = true)
    @Test fun sfExpandHeader_font200() = shot("sf_expand_header_font200", expanded = false, scaled = true)

    @Test fun sfExpandHeader_noStartPadding() = shot("sf_expand_header_noStartPadding", expanded = false, padding = PaddingValues(0.dp))

    private fun shot(name: String, expanded: Boolean, dark: Boolean = false, scaled: Boolean = false, padding: PaddingValues = PaddingValues(start = SfSpacing.m)) = captureStill("screenshots/$name.png") {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides if (scaled) Density(d.density, fontScale = 2f) else d) {
            SfTheme(dark) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.padding(SfSpacing.m).width(if (scaled) 320.dp else 360.dp)) { ExpandSample(expanded, if (scaled) "Ethan's tablet in the living room" else "Tablets", padding) }
                }
            }
        }
    }
}

@Composable
private fun ExpandSample(expanded: Boolean, title: String, padding: PaddingValues) = SfExpandHeader(
    title, "3 of 4 online", expanded, {},
    leading = { SfIconImage(SfIcon.Tablet, null) },
    contentPadding = padding,
)
