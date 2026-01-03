package com.example.voicechat

import android.app.Application
import com.google.firebase.FirebaseApp

class VoiceChatApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        com.example.voicechat.utils.CloudinaryManager.init(this)
        
        // Enable Offline Persistence explicitly
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        val settings = com.google.firebase.firestore.FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
        db.firestoreSettings = settings
    }

}
