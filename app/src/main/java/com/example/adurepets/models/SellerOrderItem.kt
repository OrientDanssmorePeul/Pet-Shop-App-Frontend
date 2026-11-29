package com.example.adurepets.models

import com.example.adurepets.enums.PetSupplyType

data class SellerOrderItem(
    val orderItemId: Int,
    val buyerName: String?,
    val buyerEmail: String?,
    val buyerPhone: String?,
    val buyerAddress: String?,
    val buyerPostalCode: String?,
    val productTitle: String,
    val productDescription: String,
    val petSupplyType: PetSupplyType,
    val forPetTypes: String,
    val quantity: Int,
    val price: Double,
    val orderItemStatus: String
)
