package com.example.voicechat.domain

data class Message(
    val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val audioUrl: String = "", // URL to the generated voice audio (TTS)
    val imageUrl: String = "",
    val timestamp: Long = 0,
    // New fields for Voice Notes / Media
    val type: String = "text", // text, audio, image
    val mediaUrl: String = "", // for voice notes or other media
    val duration: Long = 0 // duration in ms
)
