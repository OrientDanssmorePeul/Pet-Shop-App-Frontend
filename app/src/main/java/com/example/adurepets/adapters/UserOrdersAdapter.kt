package com.example.adurepets.adapters

import android.content.Context
import android.content.Intent
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.R
import com.example.adurepets.activities.DetailPetActivity
import com.example.adurepets.activities.DetailPetProductActivity
import com.example.adurepets.interfaces.OrderIdListener
import com.example.adurepets.interfaces.PetProductItemIdListener
import com.example.adurepets.models.Order
import com.example.adurepets.models.OrderItem
import com.github.penfeizhou.animation.apng.APNGDrawable
import com.github.penfeizhou.animation.loader.ResourceStreamLoader

class UserOrdersItemHolder(itemView: View): RecyclerView.ViewHolder(itemView) {
    val paymentStatus = itemView.findViewById<TextView>(R.id.orderPaymentStatus)
    val orderContent = itemView.findViewById<LinearLayout>(R.id.orderContent)
    val orderListLoadingSpinner = itemView.findViewById<ImageView>(R.id.orderListLoadingSpinner)
    val orderItemList = itemView.findViewById<RecyclerView>(R.id.orderItemList)
    val dropdownMoreBtn = itemView.findViewById<ImageView>(R.id.dropdownMoreBtn)
    val orderStatus = itemView.findViewById<TextView>(R.id.orderStatusOrd)
    val orderTotal = itemView.findViewById<TextView>(R.id.orderTotalOrd)
    val orderDate = itemView.findViewById<TextView>(R.id.orderDateOrd)
    var isOpen = false
}

class UserOrdersAdapter(private var userOrdersList: List<Order>,
                        private val onClickShowOrdItem: OrderIdListener) : RecyclerView.Adapter<UserOrdersItemHolder>() {
    private var allOrders: List<Order> = userOrdersList
    private var selectedOrderStatus = "ALL"
    private var selectedPaymentStatus = "ALL"

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): UserOrdersItemHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_fragment_user_order_card_phc, parent, false
        )
        return UserOrdersItemHolder(view)
    }


    override fun onBindViewHolder(holder: UserOrdersItemHolder, position: Int) {
        val orderItem = userOrdersList[position]

        holder.orderStatus.text = orderItem.status
        holder.orderTotal.text = "RM %.2f".format(orderItem.totalPrice)
        holder.orderDate.text = orderItem.createdAt
        holder.paymentStatus.text = orderItem.paymentStatus

        val loadingSpinAPNGDrawable = APNGDrawable(ResourceStreamLoader(
            holder.itemView.context,
            R.drawable.icons8_loading_48_apng
        ))
        holder.orderListLoadingSpinner.setImageDrawable(loadingSpinAPNGDrawable)
        loadingSpinAPNGDrawable.start()

        holder.orderContent.setOnClickListener {
            onClickShowOrdItem.onItemClickInfo(orderItem.id, holder.isOpen)
        }
    }

    override fun getItemCount(): Int = userOrdersList.size

    fun updateOrders(newOrders: List<Order>) {
        allOrders = newOrders
        applyFilters()
    }

    fun filterByStatus(status: String) {
        selectedOrderStatus = status
        applyFilters()
    }

    fun filterByPaymentStatus(status: String) {
        selectedPaymentStatus = status
        applyFilters()
    }

    private fun applyFilters() {
        userOrdersList = allOrders.filter { order ->

            val matchesOrderStatus =
                selectedOrderStatus == "ALL" ||
                        order.status.equals(
                            selectedOrderStatus,
                            ignoreCase = true
                        )

            val matchesPaymentStatus =
                selectedPaymentStatus == "ALL" ||
                        order.paymentStatus.equals(
                            selectedPaymentStatus,
                            ignoreCase = true
                        )

            matchesOrderStatus && matchesPaymentStatus
        }

        notifyDataSetChanged()
    }

    fun updateOrderItemList(context: Context, orderItemList: List<OrderItem>, orderId: Int, recyclerView: RecyclerView) {
        val userOrderPosition = userOrdersList.indexOfFirst  { it.id == orderId }

        if (userOrderPosition == -1) return

        val holder = recyclerView.findViewHolderForAdapterPosition(userOrderPosition) as? UserOrdersItemHolder

        if (holder == null) return

        holder.orderItemList.adapter = UserOrderItemsAdapter(orderItemList,
            object : PetProductItemIdListener {
                override fun onItemClickInfo(petProductId: Int?, toDelete: Boolean) {
                    val intent = Intent(context, DetailPetProductActivity::class.java)
                    intent.putExtra("petProductId", petProductId)
                    intent.putExtra("justPreview", true)
                    context.startActivity(intent)
                }
            }
        )

    }
    private fun animateChange(recyclerView: RecyclerView) {
        TransitionManager.beginDelayedTransition(
            recyclerView,
            AutoTransition().setDuration(250)
        )
    }

    fun startLoadingOrderItemList(orderId: Int, recyclerView: RecyclerView) {
        val pos = userOrdersList.indexOfFirst { it.id == orderId }
        val holder = recyclerView.findViewHolderForAdapterPosition(pos) as? UserOrdersItemHolder ?: return

        holder.dropdownMoreBtn.animate().rotation(-90f).setDuration(300).start()

        animateChange(recyclerView)
        holder.orderListLoadingSpinner.visibility = View.VISIBLE
    }

    fun stopLoadingOrderItemList(orderId: Int, recyclerView: RecyclerView) {
        val pos = userOrdersList.indexOfFirst { it.id == orderId }
        val holder = recyclerView.findViewHolderForAdapterPosition(pos) as? UserOrdersItemHolder ?: return

        animateChange(recyclerView)
        holder.orderListLoadingSpinner.visibility = View.GONE
        holder.orderItemList.visibility = View.VISIBLE
        holder.isOpen = true
    }

    fun closeOrderItemList(orderId: Int, recyclerView: RecyclerView) {
        val pos = userOrdersList.indexOfFirst { it.id == orderId }
        val holder = recyclerView.findViewHolderForAdapterPosition(pos) as? UserOrdersItemHolder ?: return
        if (!holder.isOpen) return

        holder.dropdownMoreBtn.animate().rotation(0f).setDuration(300).start()

        animateChange(recyclerView)
        holder.orderItemList.visibility = View.GONE
        holder.isOpen = false
    }

}