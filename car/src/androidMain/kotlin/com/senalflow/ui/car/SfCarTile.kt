package com.senalflow.ui.car

import androidx.car.app.CarContext
import androidx.car.app.model.CarColor
import androidx.car.app.model.GridItem
import androidx.car.app.model.OnClickListener

public sealed interface SfCarState {
    public data object Ready : SfCarState
    public data object Waiting : SfCarState
    public data class Confirmed(val line: String) : SfCarState
    public data class Problem(val line: String) : SfCarState
}

/** A grid tile in one of the three states; Waiting is a loading tile with no click listener. [text] is used in Ready only. */
public fun sfCarTile(
    context: CarContext,
    title: String,
    icon: SfCarIcon,
    state: SfCarState = SfCarState.Ready,
    text: String? = null,
    emphasised: Boolean = false,
    onClick: (() -> Unit)?,
): GridItem {
    val b = GridItem.Builder().setTitle(title)
    when (state) {
        SfCarState.Waiting -> return b.setLoading(true).build() // the library throws if a loading item has a listener
        SfCarState.Ready -> {
            b.setImage(icon.carIcon(context, if (emphasised) SfCarColors.primary else CarColor.DEFAULT))
            text?.let { b.setText(it) }
        }
        is SfCarState.Confirmed -> b.setImage(icon.carIcon(context, SfCarColors.primary)).setText(state.line)
        is SfCarState.Problem -> b.setImage(SfCarIcon.WARNING.carIcon(context, SfCarColors.problem)).setText(state.line)
    }
    onClick?.let { b.setOnClickListener(OnClickListener(it)) }
    return b.build()
}
