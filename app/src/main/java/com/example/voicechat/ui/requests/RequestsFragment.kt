package com.example.voicechat.ui.requests

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.voicechat.data.FriendRequest
import com.example.voicechat.data.RequestRepository
import com.example.voicechat.databinding.FragmentRequestsBinding
import kotlinx.coroutines.launch

class RequestsFragment : Fragment() {

    private var _binding: FragmentRequestsBinding? = null
    private val binding get() = _binding!!
    private val requestRepository = RequestRepository()
    private lateinit var adapter: RequestsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRequestsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = RequestsAdapter(emptyList(), 
            onAccept = { req -> acceptRequest(req) },
            onDecline = { req -> declineRequest(req) }
        )
        binding.rvRequests.layoutManager = LinearLayoutManager(context)
        binding.rvRequests.adapter = adapter

        loadRequests()
    }

    private fun loadRequests() {
        lifecycleScope.launch {
            val result = requestRepository.getPendingRequests()
            if (result.isSuccess) {
                val requests = result.getOrNull() ?: emptyList()
                if (requests.isEmpty()) {
                    binding.tvEmptyState.visibility = View.VISIBLE
                    binding.rvRequests.visibility = View.GONE
                } else {
                    binding.tvEmptyState.visibility = View.GONE
                    binding.rvRequests.visibility = View.VISIBLE
                    adapter.updateList(requests)
                }
            } else {
                Toast.makeText(context, "Failed to load requests", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun acceptRequest(request: FriendRequest) {
        lifecycleScope.launch {
            val result = requestRepository.acceptRequest(request)
            if (result.isSuccess) {
                Toast.makeText(context, "Accepted", Toast.LENGTH_SHORT).show()
                loadRequests() // Refresh
            } else {
                Toast.makeText(context, "Failed to accept", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun declineRequest(request: FriendRequest) {
        lifecycleScope.launch {
            val result = requestRepository.declineRequest(request.requestId)
            if (result.isSuccess) {
                Toast.makeText(context, "Declined", Toast.LENGTH_SHORT).show()
                loadRequests() // Refresh
            } else {
                Toast.makeText(context, "Failed to decline", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
