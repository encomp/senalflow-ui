package com.senalflow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * An [SfScreen] whose [content] scrolls, with a [bottom] area (main buttons) pinned below it.
 * On short windows, such as a phone in landscape, the bottom area scrolls with the content instead.
 * On Medium and Expanded widths the column keeps a readable width, centered.
 */
@Composable
public fun SfScrollScreen(
    modifier: Modifier = Modifier,
    bottom: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    SfScreen(modifier) { ScrollColumn(bottom, content) }
}

@Composable
private fun ScrollColumn(bottom: @Composable ColumnScope.() -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val width = if (sfWidth() == SfWidth.Compact) Modifier else Modifier.widthIn(max = SfSizes.readableWidth)
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val pinBottom = maxHeight >= SfSizes.pinnedBottomMinHeight
        Column(width.fillMaxSize().padding(SfSpacing.m)) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
                content()
                if (!pinBottom) Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s), content = bottom)
            }
            if (pinBottom) Column(Modifier.padding(top = SfSpacing.m), verticalArrangement = Arrangement.spacedBy(SfSpacing.s), content = bottom)
        }
    }
}
