package com.example.voicechat.ui.group

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.voicechat.R
import com.example.voicechat.domain.User

class SelectUserAdapter(
    private val users: List<User>,
    private val onSelectionChanged: (List<String>) -> Unit
) : RecyclerView.Adapter<SelectUserAdapter.ViewHolder>() {

    private val selectedUserIds = mutableSetOf<String>()

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUsername: TextView = itemView.findViewById(R.id.tvUsername)
        val ivAvatar: ImageView = itemView.findViewById(R.id.ivUserAvatar)
        val cbSelect: CheckBox = itemView.findViewById(R.id.cbSelect)
        val viewOnlineStatus: View = itemView.findViewById(R.id.viewOnlineStatus)

        fun bind(user: User) {
            val displayName = if (user.username.isNotEmpty()) user.username else "Unknown"
            tvUsername.text = displayName
            
            // Online Status
            viewOnlineStatus.visibility = if (user.isOnline) View.VISIBLE else View.GONE

            // Avatar
            val avatarUrl = if (user.profileImageUrl.isNotEmpty()) {
                user.profileImageUrl
            } else {
                "https://ui-avatars.com/api/?name=${displayName}&background=random&color=fff&size=128"
            }
            
            Glide.with(itemView.context)
                .load(avatarUrl)
                .circleCrop()
                .placeholder(R.drawable.ic_launcher)
                .into(ivAvatar)

            // Selection
            cbSelect.isChecked = selectedUserIds.contains(user.uid)
            
            itemView.setOnClickListener {
                toggleSelection(user.uid)
            }
            cbSelect.setOnClickListener {
                toggleSelection(user.uid)
            }
        }
        
        private fun toggleSelection(userId: String) {
            if (selectedUserIds.contains(userId)) {
                selectedUserIds.remove(userId)
            } else {
                selectedUserIds.add(userId)
            }
            notifyItemChanged(adapterPosition)
            onSelectionChanged(selectedUserIds.toList())
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Re-using item_user.xml but we need a checkbox.
        // Actually item_user.xml doesn't have a checkbox.
        // We should create item_user_select.xml OR programmatically add it, OR just highlight the background.
        // Let's create item_user_select.xml for clarity.
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user_select, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(users[position])
    }

    override fun getItemCount(): Int = users.size
}
