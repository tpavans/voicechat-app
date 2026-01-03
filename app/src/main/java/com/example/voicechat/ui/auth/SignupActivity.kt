package com.example.voicechat.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.voicechat.databinding.ActivitySignupBinding
import com.example.voicechat.ui.MainActivity
import com.example.voicechat.ui.profile.VoiceProfileActivity // Will create this next

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this, AuthViewModelFactory())[AuthViewModel::class.java]

        binding.btnSignup.setOnClickListener {
            val email = binding.etEmailSignup.text.toString()
            val pass = binding.etPasswordSignup.text.toString()
            val username = binding.etUsernameSignup.text.toString()
            val phone = binding.etPhoneSignup.text.toString()

            if (email.isNotEmpty() && pass.isNotEmpty() && username.isNotEmpty() && phone.isNotEmpty()) {
                viewModel.signup(email, pass, username, phone)
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tvGoToLogin.setOnClickListener {
            finish()
        }

        viewModel.user.observe(this) { result ->
            result.onSuccess {
                // Determine where to go next. For new user, VoiceProfileActivity
                // But class doesn't exist yet, we can stub it or go to Main
                // Intent(this, VoiceProfileActivity::class.java)
                 Toast.makeText(this, "Signup Success!", Toast.LENGTH_SHORT).show()
                 startActivity(Intent(this, MainActivity::class.java))
                 finish()
            }.onFailure {
                 Toast.makeText(this, "Signup Failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
