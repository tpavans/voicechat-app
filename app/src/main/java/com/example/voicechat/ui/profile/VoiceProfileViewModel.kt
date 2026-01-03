package com.example.voicechat.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.voicechat.data.ProfileRepository
import kotlinx.coroutines.launch

class VoiceProfileViewModel(private val repository: ProfileRepository) : ViewModel() {

    private val _uploadState = MutableLiveData<Result<String>>()
    val uploadState: LiveData<Result<String>> = _uploadState

    fun uploadSample(filePath: String, isPrivate: Boolean, imageUri: android.net.Uri? = null) {
        viewModelScope.launch {
            val result = repository.uploadVoiceSample(filePath, isPrivate, imageUri)
            _uploadState.postValue(result)
        }
    }
}

class VoiceProfileViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VoiceProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VoiceProfileViewModel(ProfileRepository()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
