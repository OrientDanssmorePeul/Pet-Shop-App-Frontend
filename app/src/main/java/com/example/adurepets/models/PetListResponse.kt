package com.example.adurepets.models

data class PetListResponse(
    val page: Int,
    val data: List<Pet>,
    val total: Int
)
