package com.example.voicechat.ui.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.switchMap
import com.example.voicechat.data.ChatRepository
import com.example.voicechat.domain.Message
import kotlinx.coroutines.launch

class ChatViewModel(private val repository: ChatRepository) : ViewModel() {

    private val _chatId = MutableLiveData<String>()
    
    val messages: LiveData<List<Message>> = _chatId.switchMap { id ->
        repository.getMessages(id).asLiveData()
    }

    fun setChatId(id: String) {
        _chatId.value = id
    }

    fun sendMessage(text: String) {
        val currentChatId = _chatId.value ?: return
        viewModelScope.launch {
            repository.sendMessage(currentChatId, text)
        }
    }

    fun sendImage(imageUrl: String) {
        val currentChatId = _chatId.value ?: return
        viewModelScope.launch {
            repository.sendMessage(currentChatId, "Image", imageUrl, type = "image")
        }
    }

    fun sendVoiceNote(audioUrl: String, duration: Long) {
        val currentChatId = _chatId.value ?: return
        viewModelScope.launch {
            repository.sendMessage(currentChatId, "Voice Note", type = "audio", mediaUrl = audioUrl, duration = duration)
        }
    }

    fun clearChat() {
        val currentChatId = _chatId.value ?: return
        viewModelScope.launch {
            repository.clearChat(currentChatId)
        }
    }

    fun deleteMessage(messageId: String) {
        val currentChatId = _chatId.value ?: return
        viewModelScope.launch {
            repository.deleteMessage(currentChatId, messageId)
        }
    }

    val typingUsers: LiveData<List<String>> = _chatId.switchMap { id ->
        repository.getTypingUsers(id).asLiveData()
    }

    private var typingJob: kotlinx.coroutines.Job? = null

    fun onTyping(isTyping: Boolean) {
        val currentChatId = _chatId.value ?: return
        
        if (isTyping) {
            // Cancel previous stop timer
            typingJob?.cancel()
            // Set typing true immediately
            viewModelScope.launch {
                repository.setTypingStatus(currentChatId, true)
            }
            // Auto-stop after 3 seconds of no input
            typingJob = viewModelScope.launch {
                kotlinx.coroutines.delay(3000)
                repository.setTypingStatus(currentChatId, false)
            }
        } else {
            // Explicit stop (e.g. sent message)
            typingJob?.cancel()
             viewModelScope.launch {
                repository.setTypingStatus(currentChatId, false)
            }
        }
    }
}

class ChatViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChatViewModel(ChatRepository()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
