package com.nammaskill.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.nammaskill.R
import com.nammaskill.databinding.FragmentProfileBinding
import com.nammaskill.ui.auth.AuthActivity
import com.nammaskill.utils.LocaleHelper
import com.nammaskill.utils.PrefsManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    @Inject lateinit var auth: FirebaseAuth
    @Inject lateinit var prefs: PrefsManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val user = auth.currentUser
        binding.tvPhone.text = user?.phoneNumber ?: "Guest User (Demo Mode)"
        binding.tvUid.text = user?.uid?.take(8)?.plus("...") ?: "demo_123"

        setupLanguageSpinner()

        binding.btnSaveLanguage.setOnClickListener {
            val selectedCode = when (binding.spinnerLanguage.selectedItemPosition) {
                1 -> "hi"
                2 -> "kn"
                3 -> "ta"
                4 -> "te"
                else -> "en"
            }
            
            viewLifecycleOwner.lifecycleScope.launch {
                prefs.setLanguage(selectedCode)
                LocaleHelper.setLocale(selectedCode)
                Toast.makeText(requireContext(), "Language changed! Restarting app...", Toast.LENGTH_SHORT).show()
                
                // Restart activity to apply changes to the current UI context
                requireActivity().recreate()
            }
        }

        binding.btnSignOut.setOnClickListener {
            auth.signOut()
            val intent = Intent(requireContext(), AuthActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun setupLanguageSpinner() {
        // Standard layout to ensure text visibility
        val languages = arrayOf("English", "हिन्दी (Hindi)", "ಕನ್ನಡ (Kannada)", "தமிழ் (Tamil)", "తెలుగు (Telugu)")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerLanguage.adapter = adapter

        val currentLang = prefs.getLanguageSync()
        val position = when (currentLang) {
            "hi" -> 1
            "kn" -> 2
            "ta" -> 3
            "te" -> 4
            else -> 0
        }
        binding.spinnerLanguage.setSelection(position)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
