package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfSheetSemanticsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun sheet_scrim_dismisses() {
        var dismissed = 0
        compose.setContent { SfTheme(darkTheme = false) { Box(androidx.compose.ui.Modifier.fillMaxSize()) { SfSheet({ dismissed++ }) { SfText("Add to trip") } } } }
        val scrim = compose.onNodeWithContentDescription("Close")
        assertEquals(Role.Button, scrim.fetchSemanticsNode().config.getOrNull(SemanticsProperties.Role))
        scrim.performClick()
        assertEquals(1, dismissed)
    }

    @Test fun scrim_without_a_click_is_not_a_button() {
        compose.setContent { SfTheme(darkTheme = false) { Box(androidx.compose.ui.Modifier.fillMaxSize()) { SfScrim() } } }
        compose.onNodeWithContentDescription("Close").assertDoesNotExist()
    }
}
