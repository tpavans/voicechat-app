package com.example.voicechat.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.voicechat.R
import com.example.voicechat.ui.auth.LoginActivity
import com.google.firebase.auth.FirebaseAuth
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Minimum splash time of 2 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            // Check for updates
            lifecycleScope.launch {
                val updateManager = com.example.voicechat.utils.UpdateManager(this@SplashActivity)
                updateManager.checkForUpdate {
                    // This callback runs if no update is needed or user skips optional update
                    checkAuthAndNavigate()
                }
            }
        }, 2000)
    }

    private fun checkAuthAndNavigate() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }
}
