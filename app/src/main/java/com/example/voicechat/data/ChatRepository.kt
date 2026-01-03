package com.example.voicechat.data

import com.example.voicechat.domain.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.tasks.await

class ChatRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun getMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        val listener = db.collection("chats").document(chatId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    close(e)
                    return@addSnapshotListener
                }
                val messages = snapshot?.map { doc ->
                    val data = doc.data
                    Message(
                        id = doc.id,
                        senderId = data["senderId"] as? String ?: "",
                        text = data["text"] as? String ?: "",
                        audioUrl = data["audioUrl"] as? String ?: "",
                        timestamp = data["timestamp"] as? Long ?: 0,
                        type = data["type"] as? String ?: "text",
                        mediaUrl = data["mediaUrl"] as? String ?: "",
                        duration = data["duration"] as? Long ?: 0
                    )
                } ?: emptyList()
                trySend(messages)
            }
        awaitClose { listener.remove() }
    }

    suspend fun sendMessage(chatId: String, text: String, imageUrl: String = "", type: String = "text", mediaUrl: String = "", duration: Long = 0) {
        val user = auth.currentUser ?: return
        
        // In a real app, we would call an API here to generate the voice.
        // For now, we assume the backend (Cloud Function) watches this message and adds 'audioUrl'.
        // OR we just put a placeholder URL or the user's voice sample URL to simulate "Playback".
        
        // Fetch user's voice sample to use (Simulation)
        val userProfile = db.collection("users").document(user.uid).get().await()
        val voiceSample = userProfile.getString("voiceSampleUrl") ?: ""
        
        // We will just use the voiceSample as the 'generated audio' for this MVP demo
        // so the receiver hears the SENDER'S voice sample when they tap play.
        
        val message = hashMapOf(
            "senderId" to user.uid,
            "text" to text,
            "audioUrl" to voiceSample, // Ideally, this comes from TTS API
            "imageUrl" to imageUrl,
            "timestamp" to System.currentTimeMillis(),
            "type" to type,
            "mediaUrl" to mediaUrl,
            "duration" to duration
        )
        
        db.collection("chats").document(chatId).collection("messages").add(message).await()
    }

    suspend fun clearChat(chatId: String) {
        val batch = db.batch()
        val snapshot = db.collection("chats").document(chatId).collection("messages").get().await()
        for (doc in snapshot.documents) {
            batch.delete(doc.reference)
        }
        batch.commit().await()
    }

    suspend fun deleteMessage(chatId: String, messageId: String) {
        db.collection("chats").document(chatId).collection("messages").document(messageId).delete().await()
    }

    fun getTypingUsers(chatId: String): Flow<List<String>> = callbackFlow {
        val listener = db.collection("chats").document(chatId)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    close(e)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val typingUsers = snapshot.get("typingUsers") as? List<String> ?: emptyList()
                    trySend(typingUsers)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun setTypingStatus(chatId: String, isTyping: Boolean) {
        val myUid = auth.currentUser?.uid ?: return
        val docRef = db.collection("chats").document(chatId)
        
        val update = if (isTyping) {
            com.google.firebase.firestore.FieldValue.arrayUnion(myUid)
        } else {
            com.google.firebase.firestore.FieldValue.arrayRemove(myUid)
        }
        
        // Merge to create doc if doesn't exist
        docRef.set(mapOf("lastActive" to System.currentTimeMillis()), com.google.firebase.firestore.SetOptions.merge()).await()
        docRef.update("typingUsers", update).await()
    }
}
