package com.example.adurepets.fb_models

import com.google.firebase.Timestamp
data class Message(
    val messageId: String = "",
    val senderId: String = "",
    val text: String = "",
    val createdAt: Timestamp? = null,
    val isRead: Boolean = false,
    val type: String = "text"
)