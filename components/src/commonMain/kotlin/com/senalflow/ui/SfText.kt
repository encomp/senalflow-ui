package com.senalflow.ui

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.senalflow.ui.tokens.SfCodeStyle

/** Headline is a screen title; Caption is supporting copy. */
public enum class SfTextStyle { Headline, Title, Body, Caption, Label, Mono }

/** Default keeps the surrounding content color; Muted is secondary copy. */
public enum class SfTextTone { Default, Muted, Primary, Error }

/**
 * Text in the theme's type. Mono (JetBrains Mono) is for the pairing secret only. [maxLines] with
 * [overflow] = [TextOverflow.Ellipsis] keeps long titles to a few lines at any font size.
 */
@Composable
public fun SfText(
    text: String,
    modifier: Modifier = Modifier,
    style: SfTextStyle = SfTextStyle.Body,
    tone: SfTextTone = SfTextTone.Default,
    textAlign: TextAlign = TextAlign.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val colors = MaterialTheme.colorScheme
    Text(
        text,
        modifier,
        color = when (tone) {
            SfTextTone.Default -> LocalContentColor.current
            SfTextTone.Muted -> colors.onSurfaceVariant
            SfTextTone.Primary -> colors.primary
            SfTextTone.Error -> colors.error
        },
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
        style = when (style) {
            SfTextStyle.Headline -> MaterialTheme.typography.headlineMedium
            SfTextStyle.Title -> MaterialTheme.typography.titleLarge
            SfTextStyle.Body -> MaterialTheme.typography.bodyLarge
            SfTextStyle.Caption -> MaterialTheme.typography.bodyMedium
            SfTextStyle.Label -> MaterialTheme.typography.labelLarge
            SfTextStyle.Mono -> SfCodeStyle
        },
    )
}
