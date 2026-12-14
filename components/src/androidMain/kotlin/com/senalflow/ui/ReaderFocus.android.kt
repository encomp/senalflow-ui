package com.senalflow.ui

import android.view.accessibility.AccessibilityManager
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull

/**
 * TalkBack does not follow a Compose requestFocus, so this asks Compose's node provider to give TalkBack's focus to the
 * input-focused node, only while touch exploration (TalkBack) is on.
 */
@Composable
internal actual fun rememberReaderFocus(): () -> Unit {
    val view = LocalView.current
    return remember(view) {
        {
            // runCatching: a screen-reader nicety must never crash the app (the root or node provider can be torn down).
            runCatching {
                if (view.context.getSystemService(AccessibilityManager::class.java)?.isTouchExplorationEnabled == true) {
                    // shortcut: RootForTest is Compose's test-facing root, the only way to the focused node's virtual id
                    // in Compose 1.13; move to a public API once Compose has one for accessibility focus.
                    val root = (view as? RootForTest)?.semanticsOwner?.rootSemanticsNode
                    val focused = root?.let(::findFocused)
                    if (focused != null && focused !== root) {
                        view.accessibilityNodeProvider?.performAction(focused.id, AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null)
                    }
                }
            }
        }
    }
}

private fun findFocused(node: SemanticsNode): SemanticsNode? =
    if (node.config.getOrNull(SemanticsProperties.Focused) == true) node else node.children.firstNotNullOfOrNull(::findFocused)
