package com.example.adurepets.models

data class PetProductListResponse(
    val page: Int,
    val data: List<PetProduct>,
    val total: Int
)
