package com.senalflow.ui.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.senalflow.ui.SfBadgeKind
import com.senalflow.ui.SfTabletBadge
import com.senalflow.ui.SfTitleTile
import com.senalflow.ui.rememberSfGridRows
import com.senalflow.ui.sfSameRowHeight
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

private val TITLES = listOf("Moon Bakery", "The Very Long Adventures of Moon Bakery", "Bluey", "Danny Go")

/** A lazy grid of tiles whose rows share their tallest tile's height (SfGridRows). */
@Composable
internal fun GridRowsSample() {
    val rows = rememberSfGridRows(SfSizes.titleTileMin)
    LazyVerticalGrid(
        rows.cells,
        Modifier.fillMaxWidth().heightIn(max = 900.dp), // bounded inside the showcase's scrolling column
        horizontalArrangement = Arrangement.spacedBy(SfSpacing.s),
        verticalArrangement = Arrangement.spacedBy(SfSpacing.s),
    ) {
        itemsIndexed(TITLES, key = { _, t -> t }) { i, t ->
            SfTitleTile(t, "Netflix", i, {}, Modifier.sfSameRowHeight(rows, t, i)) {
                SfTabletBadge("E", SfBadgeKind.CanPlay, "Ethan: can play")
            }
        }
    }
}
