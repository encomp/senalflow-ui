package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.senalflow.ui.testing.captureStill
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** SfListItem at 200 % font: trailing content drops under the text instead of squeezing it, and is still there. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfListItemLargeFontTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun trailing_below_text_at_font200() = captureStill("screenshots/sfListItem_trailingBelow_fontScale2.png") {
        SfTheme(false) { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.padding(SfSpacing.m).width(320.dp)) { Scaled2 { Sample() } } } }
    }

    @Test fun trailing_still_present_at_font200() {
        compose.setContent { SfTheme(false) { Scaled2 { Sample() } } }
        compose.onNodeWithContentDescription("Online").assertIsDisplayed()
    }

    @Test fun trailing_starts_below_the_supporting_text_at_font200() {
        compose.setContent { SfTheme(false) { Scaled2 { Sample() } } }
        val supportingBottom = compose.onNodeWithText(SUPPORTING).fetchSemanticsNode().boundsInRoot.bottom
        val trailingTop = compose.onNodeWithTag("trailing").fetchSemanticsNode().boundsInRoot.top
        assertTrue("trailing top $trailingTop is above supporting bottom $supportingBottom", trailingTop >= supportingBottom)
    }
}

private const val SUPPORTING = "Playing The Sea Explorers, then the long bedtime stories"

@Composable
private fun Scaled2(content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f), content = content)
}

@Composable
private fun Sample() = SfListItem(
    "Ethan's tablet",
    supporting = SUPPORTING,
    leading = SfIcon.Tablet,
    trailing = { Row(Modifier.testTag("trailing"), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) { SfStatusDot(true, contentDescription = "Online"); SfChip("Active") } },
)
