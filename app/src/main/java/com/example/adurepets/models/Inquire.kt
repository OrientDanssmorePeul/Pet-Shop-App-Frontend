package com.example.adurepets.models


data class Inquire(
    val id: Int?,
    val petId: Int?,
    val petName: String?,
    val petBreed: String?,
    val petAnimalType: String?,
    val petListType: String?,
    val userName: String?,
    val userEmail: String?,
    val userPhoneNumber: String?,
    val sellerId: Int?
)