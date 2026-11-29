
package com.example.adurepets.fragments.fg_main

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.adapters.UserOrdersAdapter
import com.example.adurepets.interfaces.OrderIdListener
import com.example.adurepets.interfaces.PetProductItemIdListener
import com.example.adurepets.activities.DetailPetProductActivity
import com.example.adurepets.models.Order
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import retrofit2.HttpException
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import com.google.android.material.button.MaterialButton
import androidx.core.graphics.toColorInt

class OrdersFragment : Fragment(R.layout.fragment_orders) {

    private lateinit var apiCall: ApiService
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: UserOrdersAdapter
    private lateinit var emptyOrderView: LinearLayout

    private var loading = false
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        apiCall = RetrofitInstance.getApi(requireContext())

        recyclerView = view.findViewById(R.id.orderList)
        emptyOrderView = view.findViewById(R.id.emptyOrderView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = UserOrdersAdapter(
            emptyList(),
            object : OrderIdListener {
                override fun onItemClickInfo(
                    orderId: Int?,
                    orderIsOpen: Boolean
                ) {
                    getOrderItemsFromOrder(orderId, orderIsOpen)
                }
            }
        )

        setupOrderStatusFilters(view)
        setupPaymentStatusFilters(view)

        recyclerView.adapter = adapter

        update()

//        parentFragmentManager.setFragmentResultListener(
//            "order_list_update",
//            viewLifecycleOwner
//        ) { _, _ ->
//            update()
//        }
    }


    private fun setupOrderStatusFilters(view: View) {
        val filters = listOf(
            R.id.btnOrderAll to "ALL",
            R.id.btnOrderPending to "PENDING",
            R.id.btnOrderProcessing to "PROCESSING",
            R.id.btnOrderShipped to "SHIPPED",
            R.id.btnOrderArriving to "ARRIVING",
            R.id.btnOrderDelivered to "DELIVERED",
            R.id.btnOrderCanceled to "CANCELED"
        )

        filters.forEach { (buttonId, status) ->
            val button = view.findViewById<MaterialButton>(buttonId)

            button.setOnClickListener {
                adapter.filterByStatus(status)

                filters.forEach { (id, value) ->
                    updateFilterButton(
                        view.findViewById(id),
                        value == status
                    )
                }

                updateFilteredEmptyState()
            }
        }
    }

    private fun setupPaymentStatusFilters(view: View) {
        val filters = listOf(
            R.id.btnPaymentAll to "ALL",
            R.id.btnPaymentUnpaid to "UNPAID",
            R.id.btnPaymentPaid to "PAID",
            R.id.btnPaymentRefunded to "REFUNDED",
            R.id.btnPaymentFailed to "FAILED"
        )

        filters.forEach { (buttonId, status) ->
            val button = view.findViewById<MaterialButton>(buttonId)

            button.setOnClickListener {
                adapter.filterByPaymentStatus(status)

                filters.forEach { (id, value) ->
                    updateFilterButton(
                        view.findViewById(id),
                        value == status
                    )
                }

                updateFilteredEmptyState()
            }
        }
    }

    private fun updateFilterButton(button: MaterialButton, selected: Boolean) {
        val backgroundColor = if (selected) "#8B5E3C".toColorInt() else "#FFFBF2".toColorInt()
        val foregroundColor = if (selected) Color.WHITE else "#1F3A2E".toColorInt()
        val strokeColor = if (selected) "#8B5E3C".toColorInt() else "#E6DCC5".toColorInt()

        button.backgroundTintList = ColorStateList.valueOf(backgroundColor)
        button.setTextColor(foregroundColor)
        button.strokeColor = ColorStateList.valueOf(strokeColor)
    }

    private fun updateFilteredEmptyState() {
        val isEmpty = adapter.itemCount == 0

        recyclerView.visibility =
            if (isEmpty) View.GONE else View.VISIBLE

        emptyOrderView.visibility =
            if (isEmpty) View.VISIBLE else View.GONE
    }



    private fun update() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = apiCall.getUserOrders()

                if (response.isSuccessful) {
                    val orders = response.body().orEmpty()

                    adapter.updateOrders(orders)

                    val isEmpty = orders.isEmpty()
                    recyclerView.visibility =
                        if (isEmpty) View.GONE else View.VISIBLE
                    emptyOrderView.visibility =
                        if (isEmpty) View.VISIBLE else View.GONE
                }
            } catch (e: Exception) {
                Log.e("ORDERS", "Failed to load orders", e)
            }
        }
    }


    private fun getOrderItemsFromOrder(
        orderId: Int?,
        orderIsOpen: Boolean
    ) {
        if (orderId == null) return

        viewLifecycleOwner.lifecycleScope.launch {
            if (orderIsOpen) {
                adapter.closeOrderItemList(orderId, recyclerView)
                return@launch
            }

            try {
                loading = true

                adapter.startLoadingOrderItemList(
                    orderId,
                    recyclerView
                )

                val response = apiCall.getPetsByOrder(orderId)

                if (response.isSuccessful) {
                    adapter.updateOrderItemList(
                        requireContext(),
                        response.body().orEmpty(),
                        orderId,
                        recyclerView
                    )
                } else {
                    Log.e(
                        "ORDERS",
                        "Failed to load order items: ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                Log.e("ORDERS", "Failed to load order items", e)
            } finally {
                loading = false

                adapter.stopLoadingOrderItemList(
                    orderId,
                    recyclerView
                )
            }
        }
    }

}
