package com.example.adurepets.interfaces

interface PetProductItemIdListener {
    fun onItemClickInfo(petProductId: Int?, toDelete: Boolean = false)
}