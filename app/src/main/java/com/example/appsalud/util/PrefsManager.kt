package com.example.appsalud.util

import android.content.Context

/** Guarda si el usuario ya vio el onboarding. */
class PrefsManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("app_salud_prefs", Context.MODE_PRIVATE)

    var isOnboardingDone: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_DONE, value).apply()

    private companion object {
        const val KEY_ONBOARDING_DONE = "onboarding_done"
    }
}
