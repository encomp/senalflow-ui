package com.senalflow.ui

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.senalflow.ui.tokens.SfCodeFieldStyle
import com.senalflow.ui.tokens.SfSizes

/**
 * Outlined text field; a non-null [error] turns it red and shows the message under it.
 * [mono] is for typing a code: JetBrains Mono, a taller field, capitals and no autocorrect.
 */
@Composable
public fun SfTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    singleLine: Boolean = true,
    mono: Boolean = false,
    placeholder: String? = null,
) {
    val textStyle = if (mono) SfCodeFieldStyle else LocalTextStyle.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.heightIn(min = if (mono) SfSizes.codeField else SfSizes.minTouchTarget),
        textStyle = textStyle,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, style = textStyle) } },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = singleLine,
        keyboardOptions = if (mono) {
            KeyboardOptions(KeyboardCapitalization.Characters, autoCorrectEnabled = false, keyboardType = KeyboardType.Ascii)
        } else {
            KeyboardOptions.Default
        },
        shape = MaterialTheme.shapes.medium,
    )
}
