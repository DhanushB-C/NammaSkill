package com.nammaskill.utils

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrefsManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("namma_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val ONBOARDING_DONE = "onboarding_done"
        private const val LANGUAGE_PREF   = "language_pref"
    }

    fun hasSeenOnboardingSync(): Boolean {
        return prefs.getBoolean(ONBOARDING_DONE, false)
    }

    fun setOnboardingDone() {
        prefs.edit().putBoolean(ONBOARDING_DONE, true).apply()
    }

    fun getLanguageSync(): String {
        return prefs.getString(LANGUAGE_PREF, "en") ?: "en"
    }

    fun setLanguage(lang: String) {
        prefs.edit().putString(LANGUAGE_PREF, lang).apply()
    }
}
