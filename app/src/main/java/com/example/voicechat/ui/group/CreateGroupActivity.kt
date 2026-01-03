package com.example.voicechat.ui.group

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.voicechat.databinding.ActivityCreateGroupBinding
import com.example.voicechat.domain.Group
import com.example.voicechat.domain.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

class CreateGroupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateGroupBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val selectedUserIds = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateGroupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvSelectUsers.layoutManager = LinearLayoutManager(this)
        
        loadUsers()
        
        binding.btnCreateGroup.setOnClickListener {
            createGroup()
        }
    }

    private fun loadUsers() {
        val currentUid = auth.currentUser?.uid ?: return
        
        db.collection("users").get()
            .addOnSuccessListener { result ->
                val userList = mutableListOf<User>()
                for (document in result) {
                    val user = document.toObject(User::class.java)
                    if (user.uid != currentUid) { // Don't show yourself
                        userList.add(user)
                    }
                }
                
                if (userList.isEmpty()) {
                    Toast.makeText(this, "No other users found to add.", Toast.LENGTH_LONG).show()
                }
                binding.rvSelectUsers.adapter = SelectUserAdapter(userList) { ids ->
                    selectedUserIds.clear()
                    selectedUserIds.addAll(ids)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error loading users", Toast.LENGTH_SHORT).show()
            }
    }

    private fun createGroup() {
        val groupName = binding.etGroupName.text.toString().trim()
        
        if (groupName.isEmpty()) {
            Toast.makeText(this, "Please enter a group name", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (selectedUserIds.isEmpty()) {
            Toast.makeText(this, "Please select at least 1 member", Toast.LENGTH_SHORT).show()
            return
        }
        
        val currentUid = auth.currentUser?.uid ?: return
        
        binding.btnCreateGroup.isEnabled = false
        binding.btnCreateGroup.text = "Creating..."
        
        val allMembers = selectedUserIds.toMutableList()
        allMembers.add(currentUid) // Add creator
        
        val groupId = UUID.randomUUID().toString()
        
        val group = Group(
            id = groupId,
            name = groupName,
            createdBy = currentUid,
            members = allMembers,
            adminIds = listOf(currentUid),
            lastMessageTimestamp = System.currentTimeMillis()
        )
        
        db.collection("groups").document(groupId).set(group)
            .addOnSuccessListener {
                Toast.makeText(this, "Group created!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error creating group: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.btnCreateGroup.isEnabled = true
                binding.btnCreateGroup.text = "Create Group"
            }
    }
}
