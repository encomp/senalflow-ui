package com.senalflow.ui.car

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Template

/** MessageTemplate: [message], one OK action that pops this screen. */
public class SfPhoneHandoffScreen(context: CarContext, private val message: String, private val ok: String) : Screen(context) {
    override fun onGetTemplate(): Template = MessageTemplate.Builder(message)
        .addAction(Action.Builder().setTitle(ok).setOnClickListener { screenManager.pop() }.build())
        .build()
}
