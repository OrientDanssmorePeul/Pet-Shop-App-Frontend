package com.example.adurepets.models

data class BasketItemResponse(
    val basketItemId: Int,
    val productInformation: PetProduct,
    val quantity: Int
)
