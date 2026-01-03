package com.example.voicechat.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class FriendRequest(
    val requestId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val receiverId: String = "",
    val status: String = "pending", // pending, accepted, declined
    val timestamp: Long = System.currentTimeMillis()
)

class RequestRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val requestsCollection = db.collection("friend_requests")
    private val usersCollection = db.collection("users")

    suspend fun sendRequest(receiverId: String, receiverName: String): Result<Boolean> {
        return try {
            val currentUser = auth.currentUser ?: return Result.failure(Exception("Not logged in"))
            
            // Check if request already exists
            val existing = requestsCollection
                .whereEqualTo("senderId", currentUser.uid)
                .whereEqualTo("receiverId", receiverId)
                .whereEqualTo("status", "pending")
                .get().await()

            if (!existing.isEmpty) {
                return Result.failure(Exception("Request already pending"))
            }

            val requestId = requestsCollection.document().id
            val request = FriendRequest(
                requestId = requestId,
                senderId = currentUser.uid,
                senderName = currentUser.displayName ?: "Unknown", // Assuming displayName is set or fetched elsewhere
                receiverId = receiverId,
                status = "pending"
            )

            requestsCollection.document(requestId).set(request).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPendingRequests(): Result<List<FriendRequest>> {
        return try {
            val currentUser = auth.currentUser ?: return Result.failure(Exception("Not logged in"))
            val snapshot = requestsCollection
                .whereEqualTo("receiverId", currentUser.uid)
                .whereEqualTo("status", "pending")
                .get().await()
            
            val requests = snapshot.toObjects(FriendRequest::class.java)
            Result.success(requests)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun acceptRequest(request: FriendRequest): Result<Boolean> {
        return try {
            // Update request status
            requestsCollection.document(request.requestId).update("status", "accepted").await()

            // Add to friends/followers collections (Bidirectional for now)
            val currentUserId = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
            
            // Add sender to current user's friend list
            usersCollection.document(currentUserId).collection("friends").document(request.senderId).set(
                mapOf("uid" to request.senderId, "timestamp" to System.currentTimeMillis())
            ).await()

            // Add current user to sender's friend list
            usersCollection.document(request.senderId).collection("friends").document(currentUserId).set(
                mapOf("uid" to currentUserId, "timestamp" to System.currentTimeMillis())
            ).await()

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun declineRequest(requestId: String): Result<Boolean> {
        return try {
            requestsCollection.document(requestId).update("status", "declined").await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
