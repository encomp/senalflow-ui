package com.senalflow.ui

import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.junit4.AndroidComposeTestRule

/** A heading keyed "h" and one row per key, each keyed by its own text. */
@Composable
internal fun HandoffSample(handoff: SfFocusHandoff, rows: List<String>) = Column {
    SfText("Rows", Modifier.semantics { heading() }.sfFocusHandoff(handoff, "h"), SfTextStyle.Title)
    rows.forEach { SfListItem(it, Modifier.semantics(mergeDescendants = true) {}.sfFocusHandoff(handoff, it)) }
}

/** Robolectric's views never enter touch mode, so the change a real tap makes is handed to the compose view. */
internal fun AndroidComposeTestRule<*, out ComponentActivity>.touchMode() = runOnUiThread {
    val composeView = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as ViewGroup
    (composeView.getChildAt(0) as ViewTreeObserver.OnTouchModeChangeListener).onTouchModeChanged(true)
}
