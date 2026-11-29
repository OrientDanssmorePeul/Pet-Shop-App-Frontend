package com.example.adurepets.models

data class PaymentResponse(
    val paymentIntentId: String?,
    val clientSecret: String?
)
