package com.example.adurepets.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.R
import com.example.adurepets.enums.RequestStatus
import com.example.adurepets.interfaces.OrderItemStatusUpdateListener
import com.example.adurepets.models.OrderItem
import com.example.adurepets.models.SellerOrderItem
import com.google.android.material.button.MaterialButton

class SellerOrderItemHistoryHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val orderStatusText: TextView = itemView.findViewById(R.id.orderStatusText)
    val productNameText: TextView = itemView.findViewById(R.id.productNameText)
    val productDescriptionText: TextView = itemView.findViewById(R.id.productDescriptionText)
    val productTypeText: TextView = itemView.findViewById(R.id.productTypeText)
    val productPetTypesText: TextView = itemView.findViewById(R.id.productPetTypesText)
    val productQuantityText: TextView = itemView.findViewById(R.id.productQuantityText)
    val buyerNameText: TextView = itemView.findViewById(R.id.buyerNameText)
    val buyerPhoneText: TextView = itemView.findViewById(R.id.buyerPhoneText)
    val buyerEmailText: TextView = itemView.findViewById(R.id.buyerEmailText)
    val buyerAddressText: TextView = itemView.findViewById(R.id.buyerAddressText)
    val buyerPostalCodeText: TextView = itemView.findViewById(R.id.buyerPostalCodeText)
    val acceptOrderButton: MaterialButton = itemView.findViewById(R.id.acceptOrderButton)
    val cancelOrderButton: MaterialButton = itemView.findViewById(R.id.cancelOrderButton)
    val orderPriceText: TextView = itemView.findViewById(R.id.orderPriceText)
}

class SellerOrderItemHistoryAdapter(private val orderItemHistoryList: List<SellerOrderItem>, private val orderItemUpdateStatus: OrderItemStatusUpdateListener): RecyclerView.Adapter<SellerOrderItemHistoryHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, position: Int): SellerOrderItemHistoryHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_fragment_order_item_card_dhb, parent, false
        )
        return SellerOrderItemHistoryHolder(view)
    }

    override fun onBindViewHolder(holder: SellerOrderItemHistoryHolder, position: Int) {
        val item = orderItemHistoryList[position]

        holder.orderStatusText.text = item.orderItemStatus
        holder.productNameText.text = item.productTitle
        holder.productDescriptionText.text = item.productDescription
        holder.productPetTypesText.text = item.forPetTypes
        holder.productQuantityText.text = "Qty: ${item.quantity}"
        holder.orderPriceText.text = "RM %.2f".format(item.price)
        holder.buyerNameText.text = item.buyerName
        holder.buyerPhoneText.text = item.buyerPhone
        holder.buyerEmailText.text = item.buyerEmail
        holder.buyerAddressText.text = item.buyerAddress
        holder.buyerPostalCodeText.text = item.buyerPostalCode
        holder.productTypeText.text =
            item.petSupplyType.toString()
                .lowercase()
                .replace("_", " ")
                .replaceFirstChar { letter ->
                    letter.uppercase()
                }
        holder.acceptOrderButton.setOnClickListener {
            orderItemUpdateStatus.onItemClickInfo(item.orderItemId,  RequestStatus.ACCEPTED)
        }
        holder.cancelOrderButton.setOnClickListener {
            orderItemUpdateStatus.onItemClickInfo(item.orderItemId,  RequestStatus.CANCELLED)
        }
    }

    override fun getItemCount(): Int = orderItemHistoryList.size
}