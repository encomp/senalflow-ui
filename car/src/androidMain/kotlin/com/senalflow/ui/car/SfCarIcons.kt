package com.senalflow.ui.car

import androidx.car.app.CarContext
import androidx.car.app.model.CarColor
import androidx.car.app.model.CarIcon
import androidx.core.graphics.drawable.IconCompat

public enum class SfCarIcon(internal val res: Int) {
    PLAY(R.drawable.sf_car_play),
    PAUSE(R.drawable.sf_car_pause),
    BACK_10(R.drawable.sf_car_back10),
    FORWARD_10(R.drawable.sf_car_forward10),
    LIST(R.drawable.sf_car_list),
    TABLET(R.drawable.sf_car_tablet),
    GROUP(R.drawable.sf_car_group),
    WARNING(R.drawable.sf_car_warning),
    PHONE(R.drawable.sf_car_phone),
    START(R.drawable.sf_car_start),
    LINE_UP(R.drawable.sf_car_lineup),
}

public fun SfCarIcon.carIcon(context: CarContext, tint: CarColor = CarColor.DEFAULT): CarIcon =
    CarIcon.Builder(IconCompat.createWithResource(context, res)).setTint(tint).build()
