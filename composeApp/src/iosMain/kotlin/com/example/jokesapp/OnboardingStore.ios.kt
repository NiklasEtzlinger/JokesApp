package com.example.jokesapp

import platform.Foundation.NSUserDefaults

private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"

actual fun isOnboardingCompleted(): Boolean =
    NSUserDefaults.standardUserDefaults.boolForKey(KEY_ONBOARDING_COMPLETED)

actual fun setOnboardingCompleted(completed: Boolean) {
    NSUserDefaults.standardUserDefaults.setBool(completed, KEY_ONBOARDING_COMPLETED)
}
