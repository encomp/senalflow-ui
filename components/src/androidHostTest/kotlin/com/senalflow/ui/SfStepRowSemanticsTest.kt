package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** TalkBack can tell which step is current, which are done, and which are still to come. */
@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfStepRowSemanticsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun step(state: SfStepState) = compose.setContent {
        SfTheme(darkTheme = false) { SfStepRow(1, "Notification access", "Lets the phone play and pause", state, doneLabel = "Allowed") }
    }

    private val row get() = compose.onNodeWithText("Notification access", useUnmergedTree = false)

    @Test fun done_step_says_its_done_label() {
        step(SfStepState.Done)
        row.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Allowed")).assertIsNotSelected()
    }

    @Test fun active_step_is_the_selected_one() {
        step(SfStepState.Active)
        row.assertIsSelected().assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription))
    }

    @Test fun waiting_step_is_neither() {
        step(SfStepState.Waiting)
        row.assertIsNotSelected().assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription))
    }
}
