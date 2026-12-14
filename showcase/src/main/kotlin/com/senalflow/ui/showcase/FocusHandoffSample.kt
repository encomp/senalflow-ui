package com.senalflow.ui.showcase

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.senalflow.ui.SfButton
import com.senalflow.ui.SfButtonVariant
import com.senalflow.ui.SfListItem
import com.senalflow.ui.SfText
import com.senalflow.ui.SfTextStyle
import com.senalflow.ui.rememberSfFocusHandoff
import com.senalflow.ui.sfFocusHandoff

private const val HEADING = "heading"
private val TABLETS = listOf("Ethan's tablet", "Nate's tablet", "Mia's tablet")

/** "Remove" hides a row and hands the focus (TalkBack's too) to the next row, the previous one when it was the last, or the heading. */
@Composable
internal fun FocusHandoffSample() {
    val handoff = rememberSfFocusHandoff()
    var rows by remember { mutableStateOf(TABLETS) }
    Column {
        SfText("Tablets", Modifier.semantics { heading() }.sfFocusHandoff(handoff, HEADING), SfTextStyle.Title)
        rows.forEachIndexed { i, name ->
            SfListItem(
                name,
                Modifier.semantics(mergeDescendants = true) {}.sfFocusHandoff(handoff, name),
                trailing = {
                    SfButton("Remove", {
                        rows = rows - name
                        handoff.moveTo(rows.getOrNull(i) ?: rows.getOrNull(i - 1) ?: HEADING)
                    }, variant = SfButtonVariant.Tonal)
                },
            )
        }
        if (rows.isEmpty()) SfButton("Bring them back", { rows = TABLETS }, variant = SfButtonVariant.Tonal)
    }
}
