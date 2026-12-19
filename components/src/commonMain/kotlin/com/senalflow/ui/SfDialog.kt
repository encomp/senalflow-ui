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
        SfDialogCard(title, confirmLabel, onConfirm, dismissLabel, onDismiss, destructive) { SfText(text, tone = SfTextTone.Muted) }
    }
}

/**
 * A dialog with your own [content] under [title], such as steps and a field, and a confirm button. With [dismissLabel]
 * there is also a dismiss button; without it the dialog has one button, and a tap outside or back still calls [onDismiss].
 * A null [confirmLabel] leaves only the dismiss button: a menu whose actions are in [content].
 */
@Composable
public fun SfDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmLabel: String?,
    onConfirm: () -> Unit = {},
    dismissLabel: String? = null,
    content: @Composable () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        SfDialogCard(title, confirmLabel, onConfirm, dismissLabel, onDismiss, destructive = false, content = content)
    }
}

// Separate from the window so screenshot tests can capture it.
@Composable
internal fun SfDialogCard(
    title: String,
    confirmLabel: String?,
    onConfirm: () -> Unit,
    dismissLabel: String?,
    onDismiss: () -> Unit,
    destructive: Boolean,
    content: @Composable () -> Unit,
) {
    Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(SfSpacing.l), verticalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            SfText(title, style = SfTextStyle.Title)
            content()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SfSpacing.s, Alignment.End)) {
                if (dismissLabel != null) SfButton(dismissLabel, onDismiss, variant = SfButtonVariant.Text)
                if (confirmLabel != null) SfButton(confirmLabel, onConfirm, variant = if (destructive) SfButtonVariant.Danger else SfButtonVariant.Filled)
            }
        }
    }
}
