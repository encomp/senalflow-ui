package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfTextToneTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun muted_is_on_surface_variant_in_light() = check(dark = false)

    @Test fun muted_is_on_surface_variant_in_dark() = check(dark = true)

    private fun check(dark: Boolean) {
        var muted = Color.Unspecified
        var expected = Color.Unspecified
        compose.setContent { SfTheme(darkTheme = dark) { muted = SfTextTone.Muted.color(); expected = MaterialTheme.colorScheme.onSurfaceVariant } }
        compose.waitForIdle()
        assertEquals(expected, muted)
    }
}
