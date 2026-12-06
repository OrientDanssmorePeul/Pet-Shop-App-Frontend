package com.example.adurepets.models

import com.example.adurepets.enums.AnimalType
import com.example.adurepets.enums.Gender
import com.example.adurepets.enums.ListingType

data class Pet(
    val id: Int? = 0,
    val name: String? = null,
    val dateOfBirth: String? = null,
    val listType: ListingType? = null,
    val price: Double? = null,
    val gender: Gender? = null,
    val description: String? = null,
    val animalType: AnimalType? = null,
    val breed: String? = null,
    val available: Boolean,
    val sellerId: Int? = null,
    val displayImage: Int? = null
)
