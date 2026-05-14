package com.nammaskill.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.nammaskill.databinding.ActivityAuthBinding
import com.nammaskill.ui.BaseActivity
import com.nammaskill.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AuthActivity : BaseActivity() {

    private lateinit var binding: ActivityAuthBinding

    @Inject lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                showError("Please enter both username and password")
                return@setOnClickListener
            }

            // Demo Login Logic
            if (username == "admin" && password == "admin123") {
                navigateToMain()
            } else if (username.contains("@") && password.length >= 6) {
                performLogin(username, password)
            } else {
                showError("Invalid credentials. Try admin / admin123")
            }
        }

        binding.btnSkipAuth.setOnClickListener {
            navigateToMain()
        }
    }

    private fun performLogin(user: String, pass: String) {
        binding.progressAuth.visibility = View.VISIBLE
        binding.tvError.visibility = View.GONE

        auth.signInWithEmailAndPassword(user, pass)
            .addOnSuccessListener {
                navigateToMain()
            }
            .addOnFailureListener { e ->
                binding.progressAuth.visibility = View.GONE
                showError("Login failed: ${e.localizedMessage}")
            }
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
