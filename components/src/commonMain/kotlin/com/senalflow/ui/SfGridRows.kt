package com.senalflow.ui

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight

/**
 * Equal heights for the items of each row of a LazyVerticalGrid (a row of [SfTitleTile]s at 200 % font). The lazy grid
 * measures every item on its own, so IntrinsicSize can't reach across a row: pass [cells] (adaptive columns of at least
 * minSize) to the grid and give every item [sfSameRowHeight]. Each item reports its own height and takes its row's
 * tallest; the extra space falls at the item's bottom. Items keep the grid's own item animations.
 *
 * Contract: an item's index is its position in the grid, and every item spans one cell. No header or full-span item may
 * come before or among the items, or the rows are counted wrong.
 */
@Stable
public class SfGridRows(minSize: Dp) {
    private val adaptive = GridCells.Adaptive(minSize)
    internal var columns by mutableIntStateOf(1)
    internal val heights = mutableStateMapOf<Any, RowHeight>() // item key to its row and own height

    /** The grid's columns, as GridCells.Adaptive(minSize) lays them out. */
    public val cells: GridCells = object : GridCells {
        override fun Density.calculateCrossAxisCellSizes(availableSize: Int, spacing: Int): List<Int> {
            val density = this
            return with(adaptive) { density.calculateCrossAxisCellSizes(availableSize, spacing) }.also { columns = it.size }
        }
    }
}

@Composable
public fun rememberSfGridRows(minSize: Dp): SfGridRows = remember(minSize) { SfGridRows(minSize) }

/**
 * Makes this grid item, with its lazy [key] and its grid position [index] (see [SfGridRows]'s contract), as tall as the
 * tallest item in its row of [rows].
 */
public fun Modifier.sfSameRowHeight(rows: SfGridRows, key: Any, index: Int): Modifier = this then SameRowHeightElement(rows, key, index)

internal data class RowHeight(val row: Int, val height: Int)

private data class SameRowHeightElement(val rows: SfGridRows, val key: Any, val index: Int) : ModifierNodeElement<SameRowHeightNode>() {
    override fun create() = SameRowHeightNode(rows, key, index)

    override fun update(node: SameRowHeightNode) {
        if (node.rows !== rows || node.key != key) node.forget()
        node.rows = rows
        node.key = key
        node.index = index
        node.invalidateMeasurement()
    }
}

private class SameRowHeightNode(var rows: SfGridRows, var key: Any, var index: Int) : Modifier.Node(), LayoutModifierNode {
    // shortcut: a new row's first frame can be uneven (the taller row-mate writes its height after the first tile measured);
    // hidden by the Rise entry. Upgrade: measure the row in a SubcomposeLayout if it shows.
    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val own = RowHeight(index / rows.columns, measurable.maxIntrinsicHeight(constraints.maxWidth))
        if (rows.heights[key] != own) rows.heights[key] = own // the row's other items read it and measure again
        val tallest = rows.heights.values.maxOf { if (it.row == own.row) it.height else 0 }
        val h = constraints.constrainHeight(tallest)
        val placeable = measurable.measure(constraints.copy(minHeight = h, maxHeight = h))
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    // A deleted or scrolled-away item no longer holds its row up.
    override fun onDetach() = forget()

    fun forget() {
        rows.heights.remove(key)
    }
}
