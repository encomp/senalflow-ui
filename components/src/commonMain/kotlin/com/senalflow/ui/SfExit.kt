package com.senalflow.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.unit.Constraints
import com.senalflow.ui.tokens.SfMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * A tile or row leaving after a confirmed delete (J29, st-out): when [exiting] turns true it shrinks to 0.85 and fades
 * out over [SfMotion.EXIT_MILLIS], then calls [onGone] once. Keep the item until then, then drop it, so the list or
 * grid's item animation closes the gap. Under reduced motion [onGone] is called at once.
 *
 * With [fold] the item fades and collapses its height over the same [SfMotion.EXIT_MILLIS] (260 ms) instead of
 * shrinking, so the items after it in a Column move up and close the gap; nothing else moves. Use the shrink on phone
 * tiles (J29, faster than the tablet's 300 ms floor, so phone only); the fold is for the Player's list, where the
 * 260 ms leave is spec-mandated. Either way: set [exiting], let [onGone] remove the item from the list, and wrap
 * each item in `key(id)` so the slot of the item that left is not reused by the next one.
 */
public fun Modifier.sfExit(exiting: Boolean, fold: Boolean = false, onGone: () -> Unit): Modifier =
    this then (if (fold) Modifier.clipToBounds() else Modifier) then SfExitElement(exiting, onGone, fold)

private data class SfExitElement(val exiting: Boolean, val onGone: () -> Unit, val fold: Boolean) : ModifierNodeElement<SfExitNode>() {
    override fun create() = SfExitNode(exiting, onGone, fold)
    override fun update(node: SfExitNode) {
        node.onGone = onGone
        node.fold = fold
        node.update(exiting)
    }
}

private class SfExitNode(var exiting: Boolean, var onGone: () -> Unit, var fold: Boolean) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {
    private val progress = Animatable(0f)
    private var job: Job? = null

    override fun onAttach() {
        if (exiting) start()
    }

    fun update(now: Boolean) {
        val was = exiting
        exiting = now
        if (now && !was) start()
        if (!now && was) {
            job?.cancel()
            coroutineScope.launch { progress.snapTo(0f) }
        }
    }

    private fun start() {
        if (currentValueOf(LocalSfReducedMotion)) {
            onGone()
            return
        }
        job = coroutineScope.launch {
            progress.animateTo(1f, tween(SfMotion.EXIT_MILLIS, easing = SfMotion.easing))
            onGone()
        }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        // Only while exiting: in an unkeyed Column a slot's node can be handed to the next item with progress still 1.
        val p0 = if (exiting) progress.value else 0f
        val height = if (fold) (placeable.height * (1f - p0)).roundToInt() else placeable.height
        return layout(placeable.width, height) {
            placeable.placeWithLayer(0, 0) {
                val p = p0
                if (fold) {
                    alpha = 1f - p
                    return@placeWithLayer
                }
                scaleX = lerp(1f, EXIT_SCALE, p)
                scaleY = scaleX
                alpha = 1f - p
            }
        }
    }
}

private const val EXIT_SCALE = 0.85f
