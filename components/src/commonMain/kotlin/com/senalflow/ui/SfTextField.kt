package com.senalflow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.keyframes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.senalflow.ui.tokens.SfMotion
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.senalflow.ui.tokens.SfCodeFieldStyle
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/**
 * Outlined text field; a non-null [error] turns it amber (the needs-attention colour, as problems are everywhere) and shows the message under it,
 * after a warning icon, in a polite live region.
 * [mono] is for typing a code: JetBrains Mono, a taller field, capitals and no autocorrect.
 * A non-null [onDone] makes the keyboard's action key Done and runs it on press, then closes the keyboard and drops focus
 * (keeps it when typing with keys).
 * [capitalization] sets the keyboard's capitals, such as Words for a name; [mono] always uses Characters.
 * A new [error] shakes its message once (AgentSetup board st-shake); one already there when first shown does not, and with [shake] false none does.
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
    shake: Boolean = true,
    onDone: (() -> Unit)? = null,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Unspecified,
) {
    val textStyle = if (mono) SfCodeFieldStyle else LocalTextStyle.current
    val shakeOffset = rememberShake(error, shake)
    val amber = LocalSfWarning.current.onContainer
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val inputMode = LocalInputModeManager.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.heightIn(min = if (mono) SfSizes.codeField else SfSizes.minTouchTarget),
        textStyle = textStyle,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, style = textStyle) } },
        isError = error != null,
        // Spec 7: an error that appears is spoken once, politely (a failed save or rename).
        // Amber always comes with an icon and words: the warning icon (decoration) sits before the message, a line tall.
        supportingText = error?.let {
            {
                Row(
                    Modifier.graphicsLayer { translationX = shakeOffset.value * density },
                    horizontalArrangement = Arrangement.spacedBy(SfSpacing.xs),
                ) {
                    val line = with(LocalDensity.current) { LocalTextStyle.current.lineHeight.toDp() }
                    SfIconImage(SfIcon.Alert, null, Modifier.size(line))
                    Text(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
        },
        singleLine = singleLine,
        keyboardOptions = (if (mono) {
            KeyboardOptions(KeyboardCapitalization.Characters, autoCorrectEnabled = false, keyboardType = KeyboardType.Ascii)
        } else {
            KeyboardOptions(capitalization = capitalization)
        }).let { if (onDone != null) it.copy(imeAction = ImeAction.Done) else it },
        // A custom onDone replaces the default Done (hide keyboard), so do both here. With keys (not touch mode) Android hands
        // focus straight back to the first focusable after clearFocus, which can be this field, reopening the keyboard: keep it.
        keyboardActions = KeyboardActions(onDone = onDone?.let {
            { it(); keyboard?.hide(); if (inputMode.inputMode == InputMode.Touch) focusManager.clearFocus() }
        }),
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            errorBorderColor = amber,
            errorLabelColor = amber,
            errorSupportingTextColor = amber,
            errorCursorColor = amber,
            errorLeadingIconColor = amber,
            errorTrailingIconColor = amber,
            errorPlaceholderColor = amber,
        ),
    )
}

/** st-shake in dp, played whenever [error] changes to a message after the first composition. */
@Composable
private fun rememberShake(error: String?, enabled: Boolean): Animatable<Float, AnimationVector1D> {
    val offset = remember { Animatable(0f) }
    val reduced = LocalSfReducedMotion.current
    val first = remember { mutableStateOf(true) }
    LaunchedEffect(error) {
        if (first.value) {
            first.value = false
            return@LaunchedEffect
        }
        if (error == null || reduced || !enabled) return@LaunchedEffect
        offset.snapTo(0f)
        offset.animateTo(0f, keyframes {
            durationMillis = SfMotion.SHAKE_MILLIS
            0f at 0 using SfMotion.easing
            SHAKE.forEachIndexed { i, dp -> dp at SfMotion.SHAKE_MILLIS * (i + 1) / (SHAKE.size + 1) using SfMotion.easing }
        })
    }
    return offset
}

// The board's keyframes at 20, 40, 60 and 80 %.
private val SHAKE = floatArrayOf(-8f, 7f, -4f, 2f)
