package com.example.adurepets.fb_models

import com.google.firebase.Timestamp

data class Conversation(
    val conversationId: String = "",
    val customerId: String = "",
    val sellerId: String = "",
    val petId: String = "",
    val petName: String = "",
    val petBreed: String = "",
    val sellerName: String = "",
    val lastMessage: String = "",
    val lastMessageAt: Timestamp? = null,
    val createdAt: Timestamp? = null
)
