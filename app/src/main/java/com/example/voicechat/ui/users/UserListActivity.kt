package com.example.voicechat.ui.users

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.voicechat.databinding.ActivityUserListBinding
import com.example.voicechat.domain.User
import com.example.voicechat.ui.chat.ChatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserListBinding
    private val db = FirebaseFirestore.getInstance()
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvUsers.layoutManager = LinearLayoutManager(this)

        fetchUsers()
    }

    private fun fetchUsers() {
        db.collection("users").get()
            .addOnSuccessListener { result ->
                val userList = mutableListOf<User>()
                for (document in result) {
                    val user = document.toObject(User::class.java)
                    // Don't show yourself in the list
                    if (user.uid != currentUserId) {
                        userList.add(user)
                    }
                }
                
                binding.rvUsers.adapter = UserAdapter(userList) { selectedUser ->
                    startChat(selectedUser)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error fetching users", Toast.LENGTH_SHORT).show()
            }
    }

    private fun startChat(user: User) {
        val intent = Intent(this, ChatActivity::class.java)
        // Generate a unique chat ID (e.g., combining UIDs sorted)
        val chatId = if (currentUserId < user.uid) {
            "${currentUserId}_${user.uid}"
        } else {
            "${user.uid}_${currentUserId}"
        }
        
        intent.putExtra("CHAT_ID", chatId)
        val nameToDisplay = if (user.username.isNotEmpty()) user.username else user.email
        intent.putExtra("OTHER_USER_NAME", nameToDisplay)
        startActivity(intent)
    }
}
