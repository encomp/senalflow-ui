package com.senalflow.ui

import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import com.senalflow.ui.tokens.SfColors
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Presses ripple in the theme's teal, light and dark; controls filled with their own colour keep their content colour. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RippleThemeTest {
    @get:Rule val compose = createComposeRule()

    @Test fun ripple_is_primary_light_and_dark_and_content_colour_on_fills() {
        val seen = mutableListOf<RippleConfiguration?>()
        compose.setContent {
            SfTheme(darkTheme = false) { seen += LocalRippleConfiguration.current }
            SfTheme(darkTheme = true) {
                seen += LocalRippleConfiguration.current
                SfContentRipple { seen += LocalRippleConfiguration.current }
            }
        }
        compose.waitForIdle()
        assertEquals(SfColors.light.primary, seen[0]?.color)
        assertEquals(SfColors.dark.primary, seen[1]?.color)
        assertEquals(Color.Unspecified, seen[2]?.color)
    }
}
