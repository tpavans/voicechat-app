package com.example.voicechat.ui.users

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.voicechat.databinding.FragmentUserListBinding
import com.example.voicechat.domain.User
import com.example.voicechat.ui.chat.ChatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserListFragment : Fragment() {

    private var _binding: FragmentUserListBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvUsers.layoutManager = LinearLayoutManager(context)
        

        
        binding.ivCurrentUserAvatar.setOnClickListener {
            startActivity(Intent(context, com.example.voicechat.ui.profile.VoiceProfileActivity::class.java))
        }
        
        // Setup Tabs
        binding.tabLayout.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                if (tab?.position == 0) {
                    fetchUsers()
                    binding.fabCreateGroup.visibility = View.GONE
                } else {
                    fetchGroups()
                    binding.fabCreateGroup.visibility = View.VISIBLE
                }
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })
        
        // Initial load
        fetchUsers()

        binding.fabCreateGroup.setOnClickListener {
            startActivity(Intent(context, com.example.voicechat.ui.group.CreateGroupActivity::class.java))
        }
    }

    private fun fetchUsers() {
        if (currentUserId.isEmpty()) return
        
        db.collection("users").get()
            .addOnSuccessListener { result ->
                val userList = mutableListOf<User>()
                for (document in result) {
                    val user = document.toObject(User::class.java)
                    // Don't show yourself in the list AND don't show private accounts
                    if (user.uid != currentUserId && !user.isPrivate) {
                        userList.add(user)
                    }
                }
                
                binding.rvUsers.adapter = UserAdapter(userList) { selectedUser ->
                    startChat(selectedUser)
                }
            }
            .addOnFailureListener {
                Toast.makeText(context, "Error fetching users", Toast.LENGTH_SHORT).show()
            }
    }

    private fun fetchGroups() {
        if (currentUserId.isEmpty()) return
        
        db.collection("groups")
            .whereArrayContains("members", currentUserId)
            .get()
            .addOnSuccessListener { result ->
                val groupList = mutableListOf<com.example.voicechat.domain.Group>()
                for (document in result) {
                    val group = document.toObject(com.example.voicechat.domain.Group::class.java)
                    groupList.add(group)
                }
                
                binding.rvUsers.adapter = com.example.voicechat.ui.group.GroupAdapter(groupList) { selectedGroup ->
                    startGroupChat(selectedGroup)
                }
            }
            .addOnFailureListener {
                Toast.makeText(context, "Error fetching groups", Toast.LENGTH_SHORT).show()
            }
    }

    private fun startChat(user: User) {
        val intent = Intent(context, ChatActivity::class.java)
        // Generate a unique chat ID (e.g., combining UIDs sorted)
        val chatId = if (currentUserId < user.uid) {
            "${currentUserId}_${user.uid}"
        } else {
            "${user.uid}_${currentUserId}"
        }
        
        intent.putExtra("CHAT_ID", chatId)
        val nameToDisplay = if (user.username.isNotEmpty()) user.username else user.email
        intent.putExtra("OTHER_USER_NAME", nameToDisplay)
        intent.putExtra("OTHER_USER_ID", user.uid)
        intent.putExtra("OTHER_USER_AVATAR", user.profileImageUrl)
        startActivity(intent)
    }

    private fun startGroupChat(group: com.example.voicechat.domain.Group) {
        val intent = Intent(context, ChatActivity::class.java)
        intent.putExtra("CHAT_ID", group.id) // Use Group ID as Chat ID
        intent.putExtra("OTHER_USER_NAME", group.name) // Group Name as Title
        // intent.putExtra("IS_GROUP", true) // If logic needs to differ
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        // Refresh list on resume (e.g. after creating group)
        if (binding.tabLayout.selectedTabPosition == 1) {
            fetchGroups()
        }
        loadCurrentUserAvatar()
    }

    private fun loadCurrentUserAvatar() {
        if (currentUserId.isNotEmpty()) {
            db.collection("users").document(currentUserId).get()
                .addOnSuccessListener { document ->
                     if (document != null) {
                         val imageUrl = document.getString("profileImageUrl")
                         if (!imageUrl.isNullOrEmpty()) {
                             try {
                                 com.bumptech.glide.Glide.with(this)
                                     .load(imageUrl)
                                     .circleCrop()
                                     .into(binding.ivCurrentUserAvatar)
                             } catch (e: Exception) {
                                 // Fragment might be detached
                             }
                         }
                     }
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
