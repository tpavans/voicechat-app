package com.example.voicechat.data

import android.net.Uri
import com.example.voicechat.utils.CloudinaryManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.io.File

class ProfileRepository {

    // Removed Firebase Storage reference
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun uploadVoiceSample(voiceFilePath: String, isPrivate: Boolean, imageUri: Uri? = null): Result<String> {
        val user = auth.currentUser ?: return Result.failure(Exception("User not logged in"))
        
        return try {
            // Upload to Cloudinary instead of Firebase Storage
            val voiceUrl = CloudinaryManager.uploadAudio(voiceFilePath)
            
            var imageUrl = ""
            if (imageUri != null) {
                imageUrl = CloudinaryManager.uploadImage(imageUri)
            }
            
            // Update Firestore Profile
            val profile = hashMapOf(
                "uid" to user.uid,
                "email" to user.email,
                "voiceSampleUrl" to voiceUrl,
                "isPrivate" to isPrivate
            )
            
            if (imageUrl.isNotEmpty()) {
                profile["profileImageUrl"] = imageUrl
            }

            db.collection("users").document(user.uid).set(profile, SetOptions.merge()).await()
            
            Result.success(voiceUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
