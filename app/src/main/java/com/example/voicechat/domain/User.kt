package com.example.voicechat.domain

data class User(
    val uid: String = "",
    val email: String = "",
    val username: String = "",
    val phone: String = "",
    val voiceSampleUrl: String = "",
    val isPrivate: Boolean = false,
    val profileImageUrl: String = "",
    val isOnline: Boolean = false,
    val lastActive: Long = 0
)
