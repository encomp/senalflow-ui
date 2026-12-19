package com.senalflow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * An [SfScreen] whose [content] scrolls, with a [bottom] area (main buttons) pinned below it.
 * On short windows, such as a phone in landscape, the bottom area scrolls with the content instead.
 * On Medium and Expanded widths the column keeps a readable width, centered, unless [readableWidth] is false (content in
 * columns, such as cards two abreast on a short, wide window, takes the whole width).
 * A [top] area (a status strip) stays pinned above the content while it takes at most a third of the height; taller (large
 * text), it scrolls with the content so nothing is cut off.
 */
@Composable
public fun SfScrollScreen(
    modifier: Modifier = Modifier,
    top: (@Composable ColumnScope.() -> Unit)? = null,
    bottom: @Composable ColumnScope.() -> Unit = {},
    readableWidth: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    SfScreen(modifier) { ScrollColumn(top, bottom, readableWidth, content) }
}

@Composable
private fun ScrollColumn(
    top: (@Composable ColumnScope.() -> Unit)?,
    bottom: @Composable ColumnScope.() -> Unit,
    readableWidth: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val width = if (!readableWidth || sfWidth() == SfWidth.Compact) Modifier else Modifier.widthIn(max = SfSizes.readableWidth)
    val currentTop by rememberUpdatedState(top)
    var topPx by remember { mutableIntStateOf(0) }
    // A strip that comes back starts pinned again, not at the last height of one that left.
    if (top == null) SideEffect { topPx = 0 }
    // Movable, so the strip keeps its state when it moves between pinned and scrolling.
    val topArea = remember {
        movableContentOf {
            currentTop?.let { area ->
                Column(
                    Modifier.fillMaxWidth().onSizeChanged { topPx = it.height },
                    verticalArrangement = Arrangement.spacedBy(SfSpacing.s),
                    content = area,
                )
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val pinBottom = maxHeight >= SfSizes.pinnedBottomMinHeight
        val pinTop = with(LocalDensity.current) { topPx.toDp() } <= maxHeight / 3
        Column(width.fillMaxSize().padding(SfSpacing.m)) {
            if (top != null && pinTop) {
                topArea()
                Spacer(Modifier.height(SfSpacing.m))
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
                if (top != null && !pinTop) topArea()
                content()
                if (!pinBottom) Column(verticalArrangement = Arrangement.spacedBy(SfSpacing.s), content = bottom)
            }
            if (pinBottom) Column(Modifier.padding(top = SfSpacing.m), verticalArrangement = Arrangement.spacedBy(SfSpacing.s), content = bottom)
        }
    }
}
