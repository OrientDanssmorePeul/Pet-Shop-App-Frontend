package com.example.adurepets.interfaces

import com.example.adurepets.enums.RequestStatus

interface OrderItemStatusUpdateListener {
    fun onItemClickInfo(orderId: Int, requestStatus: RequestStatus)
}