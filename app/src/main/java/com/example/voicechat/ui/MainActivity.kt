package com.example.voicechat.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.voicechat.databinding.ActivityMainBinding
import com.example.voicechat.ui.auth.LoginActivity
import com.example.voicechat.ui.chat.ChatActivity
import com.example.voicechat.ui.profile.VoiceProfileActivity
import com.google.firebase.auth.FirebaseAuth
import com.example.voicechat.R

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Auth Check
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(androidx.navigation.fragment.R.id.nav_host_fragment_container) as? androidx.navigation.fragment.NavHostFragment
            ?: supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as androidx.navigation.fragment.NavHostFragment
            
        val navController = navHostFragment.navController
        val bottomNav = binding.bottomNav
        
        androidx.navigation.ui.NavigationUI.setupWithNavController(bottomNav, navController)
        
        
        // Handle specific menu actions if needed, or let NavigationUI handle it via IDs matching
        // IDs in nav_graph match IDs in bottom_nav_menu, so it should auto-work.
    }

    override fun onResume() {
        super.onResume()
        com.example.voicechat.utils.PresenceManager.setOnlineStatus(true)
    }

    override fun onPause() {
        super.onPause()
        com.example.voicechat.utils.PresenceManager.setOnlineStatus(false)
    }
}
