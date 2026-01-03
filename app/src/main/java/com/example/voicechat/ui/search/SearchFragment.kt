package com.example.voicechat.ui.search

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.voicechat.data.AuthRepository
import com.example.voicechat.data.RequestRepository
import com.example.voicechat.databinding.FragmentSearchBinding
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private val authRepository = AuthRepository()
    private val requestRepository = RequestRepository()
    private lateinit var adapter: SearchAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SearchAdapter(emptyList()) { user ->
            sendFriendRequest(user)
        }
        binding.rvSearchResults.layoutManager = LinearLayoutManager(context)
        binding.rvSearchResults.adapter = adapter

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString()
                if (query.isNotEmpty()) {
                    performSearch(query)
                } else {
                    adapter.updateList(emptyList())
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun performSearch(query: String) {
        lifecycleScope.launch {
            val result = authRepository.searchUsers(query)
            if (result.isSuccess) {
                val users = result.getOrNull() ?: emptyList()
                // Filter out current user
                val currentUid = authRepository.getCurrentUser()?.uid
                val filtered = users.filter { it.uid != currentUid }
                adapter.updateList(filtered)
            }
        }
    }

    private fun sendFriendRequest(user: com.example.voicechat.domain.User) {
        lifecycleScope.launch {
            val result = requestRepository.sendRequest(user.uid, user.username)
            if (result.isSuccess) {
                Toast.makeText(context, "Request sent to ${user.username}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Failed: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
