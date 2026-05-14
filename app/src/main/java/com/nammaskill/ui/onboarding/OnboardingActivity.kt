package com.nammaskill.ui.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import com.nammaskill.databinding.ActivityOnboardingBinding
import com.nammaskill.ui.BaseActivity
import com.nammaskill.ui.auth.AuthActivity
import com.nammaskill.utils.PrefsManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class OnboardingActivity : BaseActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    @Inject lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGetStarted.setOnClickListener {
            lifecycleScope.launch {
                prefs.setOnboardingDone()
                startActivity(Intent(this@OnboardingActivity, AuthActivity::class.java))
                finish()
            }
        }

        // Language selection on onboarding
        binding.btnEnglish.setOnClickListener  { setLang("en") }
        binding.btnHindi.setOnClickListener    { setLang("hi") }
        binding.btnKannada.setOnClickListener  { setLang("kn") }
        binding.btnTamil.setOnClickListener    { setLang("ta") }
        binding.btnTelugu.setOnClickListener   { setLang("te") }
    }

    private fun setLang(lang: String) {
        lifecycleScope.launch { 
            prefs.setLanguage(lang) 
            // Recreate activity to apply the language change immediately
            recreate()
        }
    }
}
