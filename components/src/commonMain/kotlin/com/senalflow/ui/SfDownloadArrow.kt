package com.senalflow.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.senalflow.ui.tokens.SfMotion

/**
 * The download hint's arrow (TabletHint board), a 48 dp tile. Waiting ([done] false): the arrow bobs ([SfMotion.bob] x
 * 4 dp) while on screen. Done: the arrow drops 12 dp into the tray and fades over [SfMotion.MORPH_MILLIS] while the tile
 * tints to `primary` over [SfMotion.STATE_CHANGE_LONG_MILLIS] and a check shows. Still under reduced motion. Decorative.
 */
@Composable
public fun SfDownloadArrow(done: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val reduced = LocalSfReducedMotion.current
    val gate = rememberLoopGate()
    val bob = rememberLoop(SfMotion.bob, rest = 0f, run = gate.running(!done))
    val sunk = animateFloatAsState(if (done) 1f else 0f, if (reduced) snap() else tween(SfMotion.MORPH_MILLIS, easing = SfMotion.easing))
    val tile = animateColorAsState(
        if (done) colors.primary else colors.primaryContainer,
        if (reduced) snap() else tween(SfMotion.STATE_CHANGE_LONG_MILLIS, easing = SfMotion.easing),
    )
    Box(
        modifier.then(gate.modifier).size(48.dp).clip(RoundedCornerShape(14.dp)).background(tile.value).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        SfIconImage(
            SfIcon.Download, null,
            Modifier.size(26.dp).graphicsLayer {
                translationY = (bob.value * 4 + sunk.value * 12).dp.toPx()
                alpha = 1f - sunk.value
            },
            tint = colors.onPrimaryContainer,
        )
        SfIconImage(SfIcon.Check, null, Modifier.size(26.dp).graphicsLayer { alpha = sunk.value }, tint = colors.onPrimary)
    }
}
