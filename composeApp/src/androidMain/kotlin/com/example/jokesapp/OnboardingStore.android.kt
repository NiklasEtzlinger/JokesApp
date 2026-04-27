package com.example.jokesapp

import android.content.Context
import android.content.SharedPreferences

private const val PREFS_NAME = "jokes_app_prefs"
private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"

private var prefs: SharedPreferences? = null

fun initOnboardingStore(context: Context) {
    if (prefs == null) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
}

actual fun isOnboardingCompleted(): Boolean =
    prefs?.getBoolean(KEY_ONBOARDING_COMPLETED, false) ?: false

actual fun setOnboardingCompleted(completed: Boolean) {
    prefs?.edit()?.putBoolean(KEY_ONBOARDING_COMPLETED, completed)?.apply()
}
