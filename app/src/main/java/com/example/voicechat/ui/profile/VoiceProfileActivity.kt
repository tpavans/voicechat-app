package com.example.voicechat.ui.profile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.voicechat.databinding.ActivityVoiceProfileBinding
import com.example.voicechat.ui.MainActivity
import com.example.voicechat.utils.AudioRecorder
import java.io.File

class VoiceProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVoiceProfileBinding
    private lateinit var viewModel: VoiceProfileViewModel
    private val audioRecorder = AudioRecorder()
    private var voiceFilePath: String = ""
    private var selectedImageUri: android.net.Uri? = null

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                startRecording()
            } else {
                Toast.makeText(this, "Permission required to record voice", Toast.LENGTH_SHORT).show()
            }
        }
    
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            binding.ivProfile.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVoiceProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this, VoiceProfileViewModelFactory())[VoiceProfileViewModel::class.java]
        
        // internal storage path
        voiceFilePath = "${externalCacheDir?.absolutePath}/voice_sample.3gp"
        
        // Load existing profile
        val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            db.collection("users").document(currentUser.uid).get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val imageUrl = document.getString("profileImageUrl")
                        val isPrivate = document.getBoolean("isPrivate") ?: false
                        
                        binding.rbPrivate.isChecked = isPrivate
                        binding.rbPublic.isChecked = !isPrivate
                        
                        if (!imageUrl.isNullOrEmpty()) {
                            com.bumptech.glide.Glide.with(this)
                                .load(imageUrl)
                                .placeholder(android.R.drawable.ic_menu_camera)
                                .circleCrop()
                                .into(binding.ivProfile)
                        }
                    }
                }
        }

        binding.btnRecord.setOnClickListener {
            checkPermissionAndRecord()
        }
        
        binding.btnPickImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnStop.setOnClickListener {
            audioRecorder.stopRecording()
            binding.btnRecord.isEnabled = true
            binding.btnRecord.text = "Re-Record"
            binding.btnStop.isEnabled = false
            binding.btnUpload.isEnabled = true
            Toast.makeText(this, "Recording Saved locally", Toast.LENGTH_SHORT).show()
        }

        binding.btnUpload.setOnClickListener {
            binding.btnUpload.isEnabled = false // prevent double click
            binding.btnUpload.text = "Uploading..."
            
            // Check privacy setting
            val isPrivate = binding.rbPrivate.isChecked
            
            viewModel.uploadSample(voiceFilePath, isPrivate, selectedImageUri)
        }

        viewModel.uploadState.observe(this) { result ->
            binding.btnUpload.isEnabled = true
            binding.btnUpload.text = "Upload Voice Sample"
            
            result.onSuccess {
                Toast.makeText(this, "Voice Profile Created!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }.onFailure {
                Toast.makeText(this, "Upload Failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkPermissionAndRecord() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED) {
            startRecording()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun startRecording() {
        audioRecorder.startRecording(voiceFilePath)
        binding.btnRecord.isEnabled = false
        binding.btnStop.isEnabled = true
        binding.btnUpload.isEnabled = false
        Toast.makeText(this, "Recording...", Toast.LENGTH_SHORT).show()
    }
}
