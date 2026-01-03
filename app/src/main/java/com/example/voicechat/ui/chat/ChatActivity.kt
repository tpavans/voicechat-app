package com.example.voicechat.ui.chat

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.lifecycle.lifecycleScope
import com.example.voicechat.databinding.ActivityChatBinding
import com.example.voicechat.utils.CloudinaryManager
import com.google.firebase.auth.FirebaseAuth
import java.util.Locale
import kotlinx.coroutines.launch
import androidx.activity.result.contract.ActivityResultContracts

class ChatActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityChatBinding
    private lateinit var viewModel: ChatViewModel
    private lateinit var adapter: MessageAdapter
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize TTS
        tts = TextToSpeech(this, this)

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            finish()
            return
        }
        
        val chatId = intent.getStringExtra("CHAT_ID") ?: return
        val otherUserName = intent.getStringExtra("OTHER_USER_NAME")
        val otherUserId = intent.getStringExtra("OTHER_USER_ID")
        val otherUserAvatar = intent.getStringExtra("OTHER_USER_AVATAR")

        if (otherUserName != null) {
            supportActionBar?.title = otherUserName
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
        }

        // Feature 1: Display Avatar in ActionBar
        if (!otherUserAvatar.isNullOrEmpty()) {
            com.bumptech.glide.Glide.with(this)
                .asBitmap()
                .load(otherUserAvatar)
                .circleCrop()
                .into(object : com.bumptech.glide.request.target.CustomTarget<android.graphics.Bitmap>() {
                    override fun onResourceReady(resource: android.graphics.Bitmap, transition: com.bumptech.glide.request.transition.Transition<in android.graphics.Bitmap>?) {
                        val drawable = android.graphics.drawable.BitmapDrawable(resources, resource)
                        supportActionBar?.setLogo(drawable)
                        supportActionBar?.setDisplayUseLogoEnabled(true)
                        supportActionBar?.setDisplayShowHomeEnabled(true)
                    }
                    override fun onLoadCleared(placeholder: android.graphics.drawable.Drawable?) {}
                })
        }

        // Feature 2: Online Status
        if (otherUserId != null) {
            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            db.collection("users").document(otherUserId)
                .addSnapshotListener { snapshot, e ->
                    if (e != null) return@addSnapshotListener
                    
                    if (snapshot != null && snapshot.exists()) {
                        val isOnline = snapshot.getBoolean("isOnline") ?: false
                        val lastActive = snapshot.getLong("lastActive") ?: 0L
                        
                        if (isOnline) {
                            supportActionBar?.subtitle = "Online"
                        } else {
                            // Simple "Last seen" formatting
                            val timeDiff = System.currentTimeMillis() - lastActive
                            val timeString = when {
                                timeDiff < 60 * 1000 -> "Just now"
                                timeDiff < 60 * 60 * 1000 -> "${timeDiff / (60 * 1000)}m ago"
                                timeDiff < 24 * 60 * 60 * 1000 -> "${timeDiff / (60 * 60 * 1000)}h ago"
                                else -> "Offline"
                            }
                            supportActionBar?.subtitle = "Last seen: $timeString"
                        }
                    }
                }
        }

        viewModel = ViewModelProvider(this, ChatViewModelFactory())[ChatViewModel::class.java]
        viewModel.setChatId(chatId)
        
        // Pass TTS function to Adapter
        adapter = MessageAdapter(
            currentUserId = currentUser.uid,
            onPlayAudio = { textToSpeak -> speakOut(textToSpeak) },
            onPlayVoiceNote = { url -> playAudioFromUrl(url) },
            onMessageLongClick = { message ->
                // Delete Confirmation
                android.app.AlertDialog.Builder(this)
                    .setTitle("Delete Message")
                    .setMessage("Are you sure you want to delete this message?")
                    .setPositiveButton("Yes") { _, _ -> viewModel.deleteMessage(message.id) }
                    .setNegativeButton("No", null)
                    .show()
            }
        )

        // Setup Voice Effects Spinner
        val spinner: Spinner = binding.spinnerEffects
        ArrayAdapter.createFromResource(
            this,
            com.example.voicechat.R.array.voice_effects,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapter
        }

        binding.rvChat.layoutManager = LinearLayoutManager(this)
        binding.rvChat.adapter = adapter

        // Image Picker Launcher
        val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                // Upload Image
                Toast.makeText(this, "Uploading Image...", Toast.LENGTH_SHORT).show()
                lifecycleScope.launch {
                    try {
                        // We need a real file path for Cloudinary Android SDK in some cases,
                        // but MediaManager can often handle URIs if configured or we need a helper.
                        // For simplicity in this demo, assumes the SDK handles Context/Uri or we default to a basic implementation.
                        // Actually Cloudinary Android 'upload' can often take InputStream or Uri. 
                        // Let's check CloudinaryManager wrapper. It expects String filePath.
                        // We might need to copy Uri to a temp file or update CloudinaryManager to take Uri.
                        // For this hackathon mode: let's try passing the Uri.toString() or file path if possible.
                        // It's safer to use InputStream.
                        
                        // NOTE: For robustness, copying to cache file is best.
                        // User "CloudinaryManager" expects a String filePath. 
                        // Let's just create a helper to get path or duplicate uploadImage to take InputStream if needed.
                        // But I will try to use a quick FileUtil helper or assuming I can modify CloudinaryManager to take a URI? 
                        // The MediaManager.get().upload(uri) exists! 
                        // So I should update CloudinaryManager to accept 'Any' or specific Uri overload.
                        
                        // Let's assume I will update CloudinaryManager in next step to take Uri or handle it.
                        // Passing uri.toString() might work if it's file:// but content:// needs context.
                        
                        // TEMP FIX: I will update CloudinaryManager to take UriContext.
                        
                        val url = CloudinaryManager.uploadImage(uri) 
                        viewModel.sendImage(url)
                    } catch (e: Exception) {
                        Toast.makeText(this@ChatActivity, "Upload Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        binding.btnAttachImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text.toString()
            if (text.isNotEmpty()) {
                viewModel.sendMessage(text)
                binding.etMessage.text.clear()
            }
        }
        
        // Speech Recognizer
        val speechRecognizer = android.speech.SpeechRecognizer.createSpeechRecognizer(this)
        val speechRecognizerIntent = android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        speechRecognizerIntent.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        speechRecognizerIntent.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        
        speechRecognizer.setRecognitionListener(object : android.speech.RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                Toast.makeText(this@ChatActivity, "Listening...", Toast.LENGTH_SHORT).show()
                binding.etMessage.hint = "Listening..."
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                binding.etMessage.hint = "Type a message..."
            }
            override fun onError(error: Int) {
                 val errorMessage = when (error) {
                    android.speech.SpeechRecognizer.ERROR_NO_MATCH -> "No speech match"
                    android.speech.SpeechRecognizer.ERROR_NETWORK -> "Network error"
                    else -> "Error: $error"
                }
                Toast.makeText(this@ChatActivity, errorMessage, Toast.LENGTH_SHORT).show()
                binding.etMessage.hint = "Type a message..."
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val text = matches[0]
                    binding.etMessage.setText(text)
                    binding.etMessage.setSelection(text.length) // Move cursor to end
                    // Removed auto-send to match WhatsApp style (User reviews then sends)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        // Typing Indicator Input
        binding.etMessage.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s.isNullOrEmpty()) {
                     viewModel.onTyping(false)
                } else {
                     viewModel.onTyping(true)
                }
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        // Observe Typing Status
        viewModel.typingUsers.observe(this) { typingList ->
            val otherUserId = intent.getStringExtra("OTHER_USER_ID")
            if (otherUserId != null && typingList.contains(otherUserId)) {
                supportActionBar?.subtitle = "Typing..."
                // binding.tvTypingIndicator.visibility = View.VISIBLE // Alternate
            } else {
                // Revert to Online/Offline status or clear
                // Ideally we hook back into PresenceManager logic here to reset "Online"
                // For now, if not typing, the presence listener (snapshotListener) will eventually overwrite it,
                // BUT we should probably let the presence listener handle non-typing state.
                // Or simply:
                if (supportActionBar?.subtitle == "Typing...") {
                    supportActionBar?.subtitle = "Online" // Best guess fallback
                }
            }
        }
        
        val recordAudioPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                try {
                    speechRecognizer.startListening(speechRecognizerIntent)
                } catch (e: Exception) {
                    Toast.makeText(this, "Error starting voice input: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Microphone permission required for voice input", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnMic.setOnClickListener {
             if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                try {
                    speechRecognizer.startListening(speechRecognizerIntent)
                } catch (e: Exception) {
                     Toast.makeText(this, "Error starting voice input: ${e.message}", Toast.LENGTH_SHORT).show()
                }
             } else {
                 recordAudioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
             }
        }

        // Voice Note Recorder
        val audioRecorder = com.example.voicechat.utils.AudioRecorder()
        val voiceNotePath = "${externalCacheDir?.absolutePath}/voice_note_temp.3gp"
        
        binding.btnRecordVoice.setOnTouchListener { v, event ->
            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    // Start Recording
                    if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                         v.performClick() // for accessibility
                         audioRecorder.startRecording(voiceNotePath)
                         Toast.makeText(this, "Recording Voice Note...", Toast.LENGTH_SHORT).show()
                         binding.btnRecordVoice.setColorFilter(android.graphics.Color.RED)
                    } else {
                         recordAudioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                    }
                    true
                }
                android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                    // Stop Recording & Send
                    audioRecorder.stopRecording()
                    binding.btnRecordVoice.clearColorFilter()
                    
                    // Upload and Send
                    Toast.makeText(this, "Sending Voice Note...", Toast.LENGTH_SHORT).show()
                    lifecycleScope.launch {
                        try {
                            val audioUrl = CloudinaryManager.uploadAudio(voiceNotePath)
                            // Estimate duration (or get real duration from MediaMetadataRetriever if needed)
                            // For now, placeholder duration or 0
                            viewModel.sendVoiceNote(audioUrl, 0) 
                        } catch (e: Exception) {
                            Toast.makeText(this@ChatActivity, "Failed to send voice note", Toast.LENGTH_SHORT).show()
                        }
                    }
                    true
                }
                else -> false
            }
        }

        viewModel.messages.observe(this) { messages ->
            adapter.submitList(messages)
            if (messages.isNotEmpty()) {
                val lastMessage = messages.last()
                if (lastMessage.senderId != currentUser.uid) {
                     val timeDiff = System.currentTimeMillis() - lastMessage.timestamp
                     if (timeDiff < 5000) { 
                         // Only speak text messages automatically, not audio/image
                         if (lastMessage.type == "text" && lastMessage.text.isNotEmpty()) {
                             speakOut(lastMessage.text)
                         }
                     }
                }
                binding.rvChat.scrollToPosition(messages.size - 1)
            }
        }
    }
    
    // Variables for current effect settings
    private var currentPitch = 1.0f
    private var currentRate = 1.0f

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "Language not supported")
            }
        } else {
            Log.e("TTS", "Initialization failed")
        }
    }

    private fun speakOut(text: String) {
        if (binding.switchAiVoice.isChecked) {
             val repository = com.example.voicechat.data.ElevenLabsRepository()
             // Use a default voice ID (e.g., Rachel) or let user pick. Using a placeholder for now.
             // "21m00Tcm4TlvDq8ikWAM" is a common default voice ID for ElevenLabs ("Rachel").
             val voiceId = "21m00Tcm4TlvDq8ikWAM" 
             
             Toast.makeText(this, "Generating AI Voice...", Toast.LENGTH_SHORT).show()
             repository.generateAudio(text, voiceId, this) { file ->
                 runOnUiThread {
                     if (file != null) {
                         playAudio(file)
                     } else {
                         Toast.makeText(this, "AI Voice failed, using default", Toast.LENGTH_SHORT).show()
                         speakOutDefault(text)
                     }
                 }
             }
        } else {
            speakOutDefault(text)
        }
    }

    private fun speakOutDefault(text: String) {
        // Apply effects based on Spinner selection
        val position = binding.spinnerEffects.selectedItemPosition
        when (position) {
            0 -> { // Normal
                currentPitch = 1.0f
                currentRate = 1.0f
            }
            1 -> { // Chipmunk
                currentPitch = 2.0f
                currentRate = 1.1f
            }
            2 -> { // Robot
                currentPitch = 0.6f
                currentRate = 0.8f
            }
            3 -> { // Deep
                currentPitch = 0.5f
                currentRate = 0.9f
            }
        }
        
        tts?.setPitch(currentPitch)
        tts?.setSpeechRate(currentRate)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
    }
    
    private fun playAudio(file: java.io.File) {
        playAudioFromUrl(file.path)
    }

    private fun playAudioFromUrl(url: String) {
        val mediaPlayer = android.media.MediaPlayer()
        try {
            mediaPlayer.setDataSource(url)
            mediaPlayer.prepareAsync() // Use Async for network URLs
            mediaPlayer.setOnPreparedListener { 
                it.start() 
                Toast.makeText(this, "Playing Audio...", Toast.LENGTH_SHORT).show()
            }
            mediaPlayer.setOnErrorListener { mp, what, extra ->
                Toast.makeText(this, "Playback Error", Toast.LENGTH_SHORT).show()
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Playback failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }


    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(com.example.voicechat.R.menu.chat_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            com.example.voicechat.R.id.action_clear_chat -> {
                android.app.AlertDialog.Builder(this)
                    .setTitle("Clear Chat")
                    .setMessage("Are you sure you want to delete all messages?")
                    .setPositiveButton("Yes") { _, _ -> viewModel.clearChat() }
                    .setNegativeButton("No", null)
                    .show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}

