package com.example.voicechat.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.voicechat.databinding.ItemUserSearchBinding
import com.example.voicechat.domain.User

class SearchAdapter(
    private var users: List<User>,
    private val onSendRequest: (User) -> Unit
) : RecyclerView.Adapter<SearchAdapter.SearchViewHolder>() {

    inner class SearchViewHolder(val binding: ItemUserSearchBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchViewHolder {
        val binding = ItemUserSearchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SearchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {
        val user = users[position]
        holder.binding.tvUsername.text = user.username
        holder.binding.btnAction.setOnClickListener {
            onSendRequest(user)
            holder.binding.btnAction.text = "Sent"
            holder.binding.btnAction.isEnabled = false
        }
    }

    override fun getItemCount() = users.size

    fun updateList(newUsers: List<User>) {
        users = newUsers
        notifyDataSetChanged()
    }
}
