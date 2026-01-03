package com.example.voicechat.ui.settings

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.voicechat.data.AuthRepository
import com.example.voicechat.databinding.ActivitySettingsBinding
import com.example.voicechat.ui.auth.LoginActivity
import com.example.voicechat.ui.profile.VoiceProfileActivity
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val currentUser = authRepository.getCurrentUser()
        if (currentUser == null) {
            finish()
            return
        }

        // Initialize switch state (Ideally fetch from DB, but for now default or saved pref)
        // Fetching real state would require a getUser call which we can add later for perfection
        
        binding.switchPrivate.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                 val result = authRepository.updatePrivacy(isChecked)
                 if (result.isSuccess) {
                     Toast.makeText(this@SettingsActivity, "Privacy updated", Toast.LENGTH_SHORT).show()
                 } else {
                     Toast.makeText(this@SettingsActivity, "Failed to update", Toast.LENGTH_SHORT).show()
                     binding.switchPrivate.isChecked = !isChecked // Revert
                 }
            }
        }

        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, VoiceProfileActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
