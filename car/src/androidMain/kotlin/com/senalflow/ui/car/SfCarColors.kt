package com.senalflow.ui.car

import androidx.car.app.model.CarColor
import androidx.compose.ui.graphics.toArgb
import com.senalflow.ui.tokens.SfColors

/** Car colours built from the design tokens: light and dark ARGB pairs, so the host picks per theme. */
public object SfCarColors {
    public val primary: CarColor = CarColor.createCustom(SfColors.light.primary.toArgb(), SfColors.dark.primary.toArgb())
    public val problem: CarColor =
        CarColor.createCustom(SfColors.warningLight.onContainer.toArgb(), SfColors.warningDark.onContainer.toArgb())
}
