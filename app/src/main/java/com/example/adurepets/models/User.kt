package com.example.adurepets.models

data class User(
    val name: String?,
    val email: String,
    val password: String? = null,
    val address: String? = null,
    val postalCode: String? = null,
    val phoneNumber: String? = null
)

