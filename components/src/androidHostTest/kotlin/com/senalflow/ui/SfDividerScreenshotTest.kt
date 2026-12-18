package com.senalflow.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.senalflow.ui.testing.captureStill
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** SfDivider: the 1 dp hairline in light and dark. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfDividerScreenshotTest {
    @Test fun sfDivider_light() = shot("sf_divider_light", dark = false)
    @Test fun sfDivider_dark() = shot("sf_divider_dark", dark = true)

    private fun shot(name: String, dark: Boolean) = captureStill("screenshots/$name.png") {
        SfTheme(dark) {
            Surface(color = MaterialTheme.colorScheme.background) {
                Box(Modifier.padding(SfSpacing.m).width(360.dp)) { SfDivider() }
            }
        }
    }
}
