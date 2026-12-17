package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** TalkBack reads a radio row as a radio button, says whether it is the chosen one, and a null onSelect as disabled. */
@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfRadioRowSemanticsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val row get() = compose.onNodeWithText("Ethan's tablet")

    @Test fun radio_row_reads_as_radio_button() {
        compose.setContent {
            SfTheme(darkTheme = false) {
                Column(Modifier.selectableGroup()) {
                    SfRadioRow("Ethan's tablet", selected = true, onSelect = {}, supporting = "Online")
                    SfRadioRow("Nate's tablet", selected = false, onSelect = {})
                }
            }
        }
        row.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)).assertIsSelected()
        compose.onNodeWithText("Nate's tablet").assertIsNotSelected()
    }

    @Test fun tapping_selects_once() {
        var taps = 0
        compose.setContent { SfTheme(darkTheme = false) { SfRadioRow("Ethan's tablet", selected = false, onSelect = { taps++ }) } }
        row.assertIsEnabled().performClick()
        assertEquals(1, taps)
    }

    @Test fun null_onSelect_is_disabled() {
        compose.setContent { SfTheme(darkTheme = false) { SfRadioRow("Ethan's tablet", selected = false, onSelect = null) } }
        row.assertIsNotEnabled()
    }
}
