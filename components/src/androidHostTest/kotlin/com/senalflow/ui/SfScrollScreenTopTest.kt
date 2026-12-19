package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** SfScrollScreen's [top] slot: pinned above the scrolling content while it takes at most a third of the height, else it scrolls. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "w600dp-h400dp-xxhdpi")
class SfScrollScreenTopTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun short_top_stays_pinned_when_scrolled() {
        compose.setContent { SfTheme(false) { Sample(stripHeight = 80.dp) } }
        compose.onNodeWithText("Tablet 10").performScrollTo()
        compose.onNodeWithText("Strip").assertIsDisplayed()
    }

    @Test fun tall_top_scrolls_with_the_content() {
        compose.setContent { SfTheme(false) { Sample(stripHeight = 200.dp) } }
        compose.onNodeWithText("Strip").assertIsDisplayed()
        compose.onNodeWithText("Tablet 10").performScrollTo()
        compose.onNodeWithText("Strip").assertIsNotDisplayed()
    }

    @Test fun top_pinned_light() = shot("sfScrollScreen_top_light", dark = false)
    @Test fun top_pinned_dark() = shot("sfScrollScreen_top_dark", dark = true)

    private fun shot(name: String, dark: Boolean) {
        compose.setContent { SfTheme(dark, reducedMotion = true) { Sample(stripHeight = 80.dp) } }
        compose.onNodeWithText("Tablet 10").performScrollTo()
        compose.onRoot().captureRoboImage("screenshots/$name.png")
    }
}

@Composable
private fun Sample(stripHeight: Dp) = SfScrollScreen(
    Modifier.size(600.dp, 360.dp),
    top = { SfCard(Modifier.fillMaxWidth().height(stripHeight)) { SfText("Strip", style = SfTextStyle.Title) } },
) {
    repeat(10) { SfListItem("Tablet ${it + 1}", supporting = "Online") }
}
