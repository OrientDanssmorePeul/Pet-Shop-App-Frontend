package com.example.adurepets.models

import com.squareup.moshi.Json

data class Seller(
    val email: String,
    val password: String?,
    val petShopId: Int? = null,
    val phoneNumber: String? = null,
    val name: String? = null
)