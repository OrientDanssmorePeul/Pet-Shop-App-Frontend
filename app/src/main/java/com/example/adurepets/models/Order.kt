package com.example.adurepets.models

data class Order(
    val id: Int? = 0,
    val totalPrice: Double,
    val status: String,
    val paymentStatus: String,
    val createdAt: String
)
