package com.senalflow.ui

import android.content.Context

/** The app's own settings file "senalflow_splash", key "full_splash_played". Clearing the app's data shows the full splash again. */
public fun sfSplashMemory(context: Context): SfSplashMemory = object : SfSplashMemory {
    private val prefs = context.getSharedPreferences("senalflow_splash", Context.MODE_PRIVATE)
    override fun fullPlayed() = prefs.getBoolean(KEY, false)
    override fun markFullPlayed() = prefs.edit().putBoolean(KEY, true).apply()
}

private const val KEY = "full_splash_played"
