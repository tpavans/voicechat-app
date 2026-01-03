package com.example.voicechat.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    suspend fun login(email: String, pass: String): Result<FirebaseUser?> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, pass).await()
            Result.success(result.user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }




    suspend fun searchUsers(query: String): Result<List<com.example.voicechat.domain.User>> {
        return try {
            val snapshot = db.collection("users")
                .whereGreaterThanOrEqualTo("username", query)
                .whereLessThanOrEqualTo("username", query + "\uf8ff")
                .get().await()
            val users = snapshot.toObjects(com.example.voicechat.domain.User::class.java)
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePrivacy(isPrivate: Boolean): Result<Boolean> {
         return try {
             val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
             db.collection("users").document(uid).update("isPrivate", isPrivate).await()
             Result.success(true)
         } catch (e: Exception) {
             Result.failure(e)
         }
    }

    private val db = FirebaseFirestore.getInstance()

    suspend fun signup(email: String, pass: String, username: String, phone: String): Result<FirebaseUser?> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, pass).await()
            val user = result.user
            if (user != null) {
                val userData = hashMapOf(
                    "uid" to user.uid,
                    "email" to email,
                    "username" to username,
                    "phone" to phone,
                    "voiceSampleUrl" to "",
                    "isPrivate" to false
                )
                db.collection("users").document(user.uid).set(userData).await()
                Result.success(user)
            } else {
                Result.failure(Exception("User creation failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun getCurrentUser(): FirebaseUser? = auth.currentUser
}
