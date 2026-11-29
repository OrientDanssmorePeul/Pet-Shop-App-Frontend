package com.example.adurepets.models

import com.example.adurepets.enums.AnimalType
import com.example.adurepets.enums.Gender
import com.example.adurepets.enums.ListingType
import com.example.adurepets.enums.PetSupplyType
import com.example.adurepets.enums.RequestStatus
import java.time.LocalDate

data class OrderItem(
    val id: Int?,
    val orderId: Int?,
    val productId: Int?,
    val petShopId: Int?,
    val orderItemStatus: RequestStatus?,
    val quantity: Int?,
    val price: Double?,
    val productTitle: String?,
    val productDescription: String?,
    val petSupplyType: PetSupplyType?,
    val forPetTypes: String?
)