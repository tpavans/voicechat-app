package com.example.voicechat.domain

data class Group(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val createdBy: String = "",
    val members: List<String> = emptyList(), // List of User UIDs
    val adminIds: List<String> = emptyList(), // List of Admin UIDs
    val iconUrl: String = "",
    val lastMessage: String = "",
    val lastMessageTimestamp: Long = 0
)
