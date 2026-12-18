package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** TalkBack reads the header as a button that says Collapsed or Expanded, and it is at least 48 dp tall. */
@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfExpandHeaderSemanticsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun state(text: String) = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, text)

    @Test fun expandHeader_says_state_and_toggles() {
        var taps = 0
        var expanded by mutableStateOf(false)
        compose.setContent { SfTheme(darkTheme = false) { SfExpandHeader("Tablets", "3 online", expanded, { taps++ }) } }
        val header = compose.onNodeWithText("Tablets")
        header.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)).assert(state("Collapsed"))
        header.performClick()
        assertEquals(1, taps)
        compose.runOnIdle { expanded = true }
        header.assert(state("Expanded"))
    }

    @Test fun expandHeader_is_48dp() {
        compose.setContent { SfTheme(darkTheme = false) { SfExpandHeader("Tablets", "3 online", false, {}) } }
        compose.onNodeWithText("Tablets").assertHeightIsAtLeast(48.dp)
    }

    @Test fun expandHeader_contentPadding_defaults_to_16dp_and_can_be_changed() {
        var padding by mutableStateOf<PaddingValues?>(null)
        compose.setContent {
            SfTheme(darkTheme = false) {
                val p = padding
                if (p == null) SfExpandHeader("Tablets", "3 online", false, {}) else SfExpandHeader("Tablets", "3 online", false, {}, contentPadding = p)
            }
        }
        compose.onNodeWithText("Tablets", useUnmergedTree = true).assertLeftPositionInRootIsEqualTo(SfSpacing.m)
        compose.runOnIdle { padding = PaddingValues(0.dp) }
        compose.onNodeWithText("Tablets", useUnmergedTree = true).assertLeftPositionInRootIsEqualTo(0.dp)
    }
}
