package com.nammaskill

import android.app.Application
import com.google.firebase.database.FirebaseDatabase
import com.nammaskill.utils.LocaleHelper
import com.nammaskill.utils.PrefsManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class NammaSkillApp : Application() {

    @Inject lateinit var prefs: PrefsManager

    override fun onCreate() {
        super.onCreate()
        
        // 1. Initialize Firebase Persistence
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        } catch (e: Exception) {}

        // 2. Initialize Language Preference
        val lang = prefs.getLanguageSync()
        LocaleHelper.setLocale(lang)
    }
}
