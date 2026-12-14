package com.senalflow.ui

import android.accessibilityservice.AccessibilityServiceInfo
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfFocusHandoffTalkBackTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private lateinit var handoff: SfFocusHandoff

    @Test fun reader_focus_follows() = assertEquals(listOf("b"), moveToB(talkBack = true, reader = true))
    @Test fun no_reader_when_false() = assertEquals(emptyList<String>(), moveToB(talkBack = true, reader = false))
    @Test fun no_reader_without_talkback() = assertEquals(emptyList<String>(), moveToB(talkBack = false, reader = true))

    private fun moveToB(talkBack: Boolean, reader: Boolean): List<String> {
        if (talkBack) talkBackOn()
        compose.setContent { SfTheme(false) { handoff = rememberSfFocusHandoff(); HandoffSample(handoff, listOf("a", "b", "c")) } }
        compose.waitForIdle()
        compose.touchMode()
        val log = readerFocusLog()
        compose.runOnIdle { handoff.moveTo("b", reader) }
        compose.onNodeWithText("b").assertIsFocused()
        return log
    }

    /** TalkBack is on: touch exploration, as Compose reads it. */
    private fun talkBackOn() = shadowOf(compose.activity.getSystemService(AccessibilityManager::class.java)).run {
        setEnabled(true)
        setTouchExplorationEnabled(true)
        setEnabledAccessibilityServiceList(listOf(AccessibilityServiceInfo()))
    }

    /**
     * The first text of each node TalkBack's focus is moved to, read as the move is sent: Robolectric clears that focus again
     * at its next traversal, because the test window is not visible. (A copy of showtrip's DevicesScreenTest helper.)
     */
    private fun readerFocusLog(): List<String> {
        val log = mutableListOf<String>()
        compose.runOnIdle {
            val view = (compose.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as ViewGroup).getChildAt(0)
            (view.parent as View).accessibilityDelegate = object : View.AccessibilityDelegate() {
                override fun onRequestSendAccessibilityEvent(host: ViewGroup, child: View, event: AccessibilityEvent): Boolean {
                    if (event.eventType == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) {
                        val nodes = generateSequence(listOf((view as RootForTest).semanticsOwner.rootSemanticsNode)) { level ->
                            level.flatMap { it.children }.ifEmpty { null }
                        }.flatten()
                        val focused = nodes.firstOrNull { view.accessibilityNodeProvider.createAccessibilityNodeInfo(it.id)?.isAccessibilityFocused == true }
                        log += focused?.config?.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text.toString()
                    }
                    return super.onRequestSendAccessibilityEvent(host, child, event)
                }
            }
        }
        return log
    }
}
