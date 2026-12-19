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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

/**
 * SfListItem in a narrow cell: the trailing content moves under the text when the text beside it would get under 80 dp, or
 * under 108 dp with a title that would wrap.
 */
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

    // 88 dp beside the trailing (a 360 dp phone's row): a title that fits keeps it beside; a title that would wrap puts it under.
    @Test fun tight_row_keeps_trailing_beside_a_title_that_fits() {
        var title by mutableStateOf("Mia")
        compose.setContent { SfTheme(false) { Box(Modifier.width(320.dp)) { Sample(headline = title) } } }
        assertTrue("beside a short title", !trailingUnder())
        title = "Nate's tablet in the car"
        compose.waitForIdle()
        assertTrue("under a title that would wrap", trailingUnder())
    }

    // The trailing word changes (a status updates): the place follows the new width both ways, not the first one it saw.
    @Test fun trailing_follows_its_own_width() {
        var word by mutableStateOf(LONG_WORD)
        compose.setContent { SfTheme(false) { Box(Modifier.width(340.dp)) { Sample(word) } } }
        assertTrue("a long word is under the text", trailingUnder())
        word = "On"
        compose.waitForIdle()
        assertTrue("a short word is beside the text", !trailingUnder())
        word = LONG_WORD
        compose.waitForIdle()
        assertTrue("a long word is under the text again", trailingUnder())
    }

    /** Under the text, which keeps its width; a beside trailing that squeezed the text to nothing is not "beside" either. */
    private fun trailingUnder(): Boolean {
        val supporting = compose.onNodeWithText(SUPPORTING).fetchSemanticsNode().boundsInRoot
        assertTrue("the supporting line has no width", supporting.width > 0f)
        return compose.onNodeWithTag("trailing").fetchSemanticsNode().boundsInRoot.top >= supporting.bottom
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

private const val LONG_WORD = "Offline since this morning"
private const val SUPPORTING = "Seen 2 min ago. Keep the tablet charging overnight to stay linked."

@Composable
private fun Sample(word: String = "Offline", headline: String = "Nate's tablet") = SfListItem(
    headline,
    supporting = SUPPORTING,
    leading = SfIcon.Tablet,
    trailing = {
        Row(Modifier.testTag("trailing"), Arrangement.spacedBy(SfSpacing.s), Alignment.CenterVertically) {
            SfStatusDot(false, contentDescription = "Offline")
            SfText(word)
            SfIconButton(SfIcon.More, "More for Nate's tablet", {})
        }
    },
)
