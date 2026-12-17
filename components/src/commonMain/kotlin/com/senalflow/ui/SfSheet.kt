package com.senalflow.ui

import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.senalflow.ui.tokens.SfMotion
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * A bottom sheet (AddToTrip board). Draw it over the screen's content, inside a [Box]: it fills that box with a scrim
 * (a tap calls [onDismiss]) and puts a card of [content] at the bottom, at most 640 dp wide and centred. The card rises
 * from its own height over [SfMotion.SHEET_MILLIS] and pads the navigation bar and the keyboard. Back is the caller's
 * (a NavigationBackHandler), so the sheet leaves the screen the same way as any other.
 */
@Composable
public fun SfSheet(onDismiss: () -> Unit, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier.fillMaxSize()) {
        SfScrim(onDismiss)
        Surface(
            Modifier.align(Alignment.BottomCenter).widthIn(max = SfSizes.sheetMaxWidth).fillMaxWidth().sfEnter(kind = SfEnter.Sheet),
            shape = RoundedCornerShape(topStart = SfSizes.sheetCorner, topEnd = SfSizes.sheetCorner),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))
                    .padding(SfSpacing.m),
                content = content,
            )
        }
    }
}

/**
 * The dim layer behind a sheet, on its own: fills its box, fades in over [SfMotion.STATE_CHANGE_MILLIS] (a snap under reduced
 * motion) and takes every tap. A tap calls [onClick] (spoken as "Close"); with null the tap is only eaten, for a screen that
 * must wait (an Undo window).
 */
@Composable
public fun SfScrim(onClick: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val scrim = MaterialTheme.colorScheme.scrim
    val fade by rememberOnce(Unit, if (LocalSfReducedMotion.current) snap() else tween(SfMotion.STATE_CHANGE_MILLIS, easing = SfMotion.easing))
    val base = modifier.fillMaxSize().drawBehind { drawRect(scrim, alpha = SCRIM_ALPHA * fade) }
    Box(
        if (onClick == null) base.pointerInput(Unit) { detectTapGestures() }
        else base.semantics { contentDescription = "Close" }
            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick),
    )
}

private const val SCRIM_ALPHA = 0.32f
