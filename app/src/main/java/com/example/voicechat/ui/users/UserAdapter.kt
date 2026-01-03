package com.example.voicechat.ui.users

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.voicechat.R
import com.example.voicechat.domain.User

class UserAdapter(
    private val users: List<User>,
    private val onUserClick: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUsername: TextView = itemView.findViewById(R.id.tvUsername)
        val ivAvatar: ImageView = itemView.findViewById(R.id.ivUserAvatar)
        val viewOnlineStatus: View = itemView.findViewById(R.id.viewOnlineStatus)
        
        fun bind(user: User) {
            val displayName = if (user.username.isNotEmpty()) user.username else "Unknown"
            tvUsername.text = displayName
            
            // Online Status (Trust isOnline flag for now)
            viewOnlineStatus.visibility = if (user.isOnline) View.VISIBLE else View.GONE
            
            // Generate Avatar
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
                
            itemView.setOnClickListener { onUserClick(user) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(users[position])
    }

    override fun getItemCount(): Int = users.size
}
