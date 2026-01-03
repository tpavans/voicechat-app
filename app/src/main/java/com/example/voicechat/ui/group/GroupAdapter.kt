package com.example.voicechat.ui.group

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.voicechat.R
import com.example.voicechat.domain.Group

class GroupAdapter(
    private val groups: List<Group>,
    private val onGroupClick: (Group) -> Unit
) : RecyclerView.Adapter<GroupAdapter.GroupViewHolder>() {

    inner class GroupViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvGroupName: TextView = itemView.findViewById(R.id.tvUsername) // Reusing item_user.xml IDs
        val ivIcon: android.widget.ImageView = itemView.findViewById(R.id.ivUserAvatar)
        val tvSubtext: TextView? = null // Could use a subtitle if layout had one

        fun bind(group: Group) {
            tvGroupName.text = group.name
            // Default icon or specific icon
            ivIcon.setImageResource(android.R.drawable.ic_menu_myplaces) // Placeholder group icon
            
            // Reusing item_user.xml which has online status view. We should hide it.
            itemView.findViewById<View>(R.id.viewOnlineStatus)?.visibility = View.GONE
            
            itemView.setOnClickListener { onGroupClick(group) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        // Reuse item_user.xml for consistency
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return GroupViewHolder(view)
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        holder.bind(groups[position])
    }

    override fun getItemCount(): Int = groups.size
}
