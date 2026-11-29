package com.example.adurepets.interfaces

interface PetItemIdListener {
    fun onItemClickInfo(petId: Int?)
    fun onItemClickUnLike(petId: Int?, unLike: Boolean = false)
}