package com.example.adurepets.fragments.fg_dashboard

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.adapters.SellerOrderItemHistoryAdapter
import com.example.adurepets.enums.RequestStatus
import com.example.adurepets.interfaces.OrderItemStatusUpdateListener
import kotlinx.coroutines.launch
import retrofit2.HttpException


class SellerHistoryFragment : DialogFragment(R.layout.fragment_seller_history, ) {

    private lateinit var api: ApiService

    private lateinit var recyclerView: RecyclerView

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        api = RetrofitInstance.getApi(requireContext())
        recyclerView = view.findViewById(R.id.historyOrderList)

        update()

        parentFragmentManager.setFragmentResultListener(
            "refresh_history",
            viewLifecycleOwner
        ) { _, _ -> update() }
    }

    fun update() {
        lifecycleScope.launch {
            try {
                val response = api.getSellerUserOrderHistory()

                if (response.isSuccessful) {
                    recyclerView.adapter = SellerOrderItemHistoryAdapter(response.body()!!, object : OrderItemStatusUpdateListener {
                        override fun onItemClickInfo(orderId: Int, requestStatus: RequestStatus) {
                            onUpdateStatus(orderId, requestStatus)
                        }
                    })
                }
            } catch (e: HttpException) {
                Log.d("SSDSDAW", "BHBHBB", e)
            } catch (e: Exception) {
                Log.d("SSDSDAW", "BHBHBB", e)

            }
        }
    }

    fun onUpdateStatus(orderId: Int, requestStatus: RequestStatus) {
        lifecycleScope.launch {
            try {
                val response = api.updateSellersUserOrder(orderId, requestStatus)
                if (response.isSuccessful) {
                    parentFragmentManager.setFragmentResult(
                        "refresh_history",
                        Bundle()
                    )
                    update()
                }
            } catch (e: HttpException) {
                Log.d("EEEEEEE", "NJNJ", e)
            } catch (e: Exception) {
                Log.d("EEEEEEE", "NJNJ", e)
            }
        }
    }
}