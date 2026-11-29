package com.example.adurepets.models

import com.example.adurepets.enums.PetSupplyType

data class PetProduct(
    val id: Int?,
    val petProductImageId: Int? = null,
    val petShopId: Int? = null,
    val petSupplyType: PetSupplyType?,
    val forPetTypes: String?,
    val title: String?,
    val description: String?,
    val price: Double?,
    val stockQuantity: Int?,
    val placedOrderQuantity: Int?
)