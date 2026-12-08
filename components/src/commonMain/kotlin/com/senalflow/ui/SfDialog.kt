package com.senalflow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import com.senalflow.ui.tokens.SfSpacing

/** A confirm dialog: [title], [text], a dismiss and a confirm button. [destructive] makes confirm red. */
@Composable
public fun SfDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    Dialog(onDismissRequest = onDismiss) {
        SfDialogCard(title, text, confirmLabel, onConfirm, dismissLabel, onDismiss, destructive)
    }
}

// Separate from the window so screenshot tests can capture it.
@Composable
internal fun SfDialogCard(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String,
    onDismiss: () -> Unit,
    destructive: Boolean,
) {
    Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(SfSpacing.l), verticalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            SfText(title, style = SfTextStyle.Title)
            SfText(text, tone = SfTextTone.Muted)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SfSpacing.s, Alignment.End)) {
                SfButton(dismissLabel, onDismiss, variant = SfButtonVariant.Text)
                SfButton(confirmLabel, onConfirm, variant = if (destructive) SfButtonVariant.Danger else SfButtonVariant.Filled)
            }
        }
    }
}
