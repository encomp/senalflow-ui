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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** SfListItem in a narrow cell: when the text would get under 120 dp, the trailing content moves under the text. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfListItemNarrowTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun narrow_cell_puts_trailing_under_the_text() {
        compose.setContent { SfTheme(false) { Box(Modifier.width(276.dp)) { Sample() } } }
        val supportingBottom = compose.onNodeWithText(SUPPORTING).fetchSemanticsNode().boundsInRoot.bottom
        val trailingTop = compose.onNodeWithTag("trailing").fetchSemanticsNode().boundsInRoot.top
        assertTrue("trailing top $trailingTop is above supporting bottom $supportingBottom", trailingTop >= supportingBottom)
    }

    @Test fun wide_cell_keeps_trailing_beside_the_text() {
        compose.setContent { SfTheme(false) { Box(Modifier.width(400.dp)) { Sample() } } }
        val headline = compose.onNodeWithText("Nate's tablet").fetchSemanticsNode().boundsInRoot
        val trailing = compose.onNodeWithTag("trailing").fetchSemanticsNode().boundsInRoot
        assertTrue("trailing left ${trailing.left} is not right of the headline ${headline.right}", trailing.left >= headline.right)
    }

    @Test fun narrow_light() = shot("sfListItem_narrow_light", dark = false, width = 276.dp)
    @Test fun narrow_dark() = shot("sfListItem_narrow_dark", dark = true, width = 276.dp)

    // Through the rule, not captureStill: the trailing moves once the row has measured (one frame later).
    private fun shot(name: String, dark: Boolean, width: Dp) {
        compose.setContent {
            SfTheme(dark, reducedMotion = true) {
                Surface(Modifier.testTag("cell"), color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.padding(SfSpacing.m).width(width)) { Sample() }
                }
            }
        }
        compose.onNodeWithTag("cell").captureRoboImage("screenshots/$name.png")
    }
}

private const val SUPPORTING = "Seen 2 min ago. Keep the tablet charging overnight to stay linked."

@Composable
private fun Sample() = SfListItem(
    "Nate's tablet",
    supporting = SUPPORTING,
    leading = SfIcon.Tablet,
    trailing = {
        Row(Modifier.testTag("trailing"), Arrangement.spacedBy(SfSpacing.s), Alignment.CenterVertically) {
            SfStatusDot(false, contentDescription = "Offline")
            SfText("Offline")
            SfIconButton(SfIcon.More, "More for Nate's tablet", {})
        }
    },
)
