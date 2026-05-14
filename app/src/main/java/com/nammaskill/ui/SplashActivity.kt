package com.nammaskill.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.nammaskill.ui.auth.AuthActivity
import com.nammaskill.ui.onboarding.OnboardingActivity
import com.nammaskill.utils.LocaleHelper
import com.nammaskill.utils.PrefsManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : ComponentActivity() {

    @Inject lateinit var auth: FirebaseAuth
    @Inject lateinit var prefs: PrefsManager

    override fun attachBaseContext(newBase: Context) {
        // Apply language preference to Splash context
        val lang = PrefsManager(newBase).getLanguageSync()
        super.attachBaseContext(LocaleHelper.updateBaseContextLocale(newBase, lang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // installSplashScreen must be called before super.onCreate
        installSplashScreen()
        super.onCreate(savedInstanceState)
        
        lifecycleScope.launch {
            delay(1500)
            
            val destination = when {
                !prefs.hasSeenOnboardingSync() -> OnboardingActivity::class.java
                auth.currentUser == null    -> AuthActivity::class.java
                else                        -> MainActivity::class.java
            }

            startActivity(Intent(this@SplashActivity, destination))
            finish()
        }
    }
}
