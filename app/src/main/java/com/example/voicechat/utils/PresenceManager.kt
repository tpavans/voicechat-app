package com.example.voicechat.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

object PresenceManager {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun setOnlineStatus(isOnline: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        
        val update = hashMapOf<String, Any>(
            "isOnline" to isOnline,
            "lastActive" to System.currentTimeMillis()
        )
        
        db.collection("users").document(uid).set(update, SetOptions.merge())
    }
}
