package com.senalflow.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.senalflow.ui.tokens.SfCodeStyle

public enum class SfTextStyle { Title, Body, Label, Mono }

/** Text in the theme's type. Mono (JetBrains Mono) is for the pairing secret only. */
@Composable
public fun SfText(text: String, modifier: Modifier = Modifier, style: SfTextStyle = SfTextStyle.Body) {
    Text(
        text,
        modifier,
        style = when (style) {
            SfTextStyle.Title -> MaterialTheme.typography.titleLarge
            SfTextStyle.Body -> MaterialTheme.typography.bodyLarge
            SfTextStyle.Label -> MaterialTheme.typography.labelLarge
            SfTextStyle.Mono -> SfCodeStyle
        },
    )
}
