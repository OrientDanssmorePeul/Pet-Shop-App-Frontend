package com.example.adurepets.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.R
import com.example.adurepets.enums.RequestStatus
import com.example.adurepets.interfaces.OrderItemStatusUpdateListener
import com.example.adurepets.models.Inquire
import com.example.adurepets.models.OrderItem
import com.google.android.material.button.MaterialButton

class SellerOrderHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//    val tvOrderId: TextView = itemView.findViewById(R.id.tvOrderId)
//    val tvPetName: TextView = itemView.findViewById(R.id.tvPetName)
//    val tvPetTypeBreed: TextView = itemView.findViewById(R.id.tvPetTypeBreed)
//    val tvPetDetails: TextView = itemView.findViewById(R.id.tvPetDetails)
//    val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
//    val btnAccept: MaterialButton = itemView.findViewById(R.id.btnAccept)
//    val btnCancelled: MaterialButton = itemView.findViewById(R.id.btnCancel)
//    val tvUserOrderEmail: TextView = itemView.findViewById(R.id.tvUserOrderEmail)
}

class SellerOrderItemRequestAdapter(private val sellerOrderList: List<Inquire>, private val orderItemUpdateStatus: OrderItemStatusUpdateListener): RecyclerView.Adapter<SellerOrderHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, position: Int): SellerOrderHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_fragment_order_item_card_dhb, parent, false
        )
        return SellerOrderHolder(view)
    }

    override fun onBindViewHolder(holder: SellerOrderHolder, position: Int) {
        val item = sellerOrderList[position]

//        holder.tvOrderId.text = "Order #${item.orderId}"
//        holder.tvPetName.text = item.petName
//        holder.tvPetTypeBreed.text = "${item.petAnimalType} • ${item.petBreed}"
//        holder.tvPetDetails.text = "${item.petGender} • ${item.petAge}"
//        holder.tvPrice.text = "RM %.2f".format(item.price)
//
//        holder.btnAccept.setOnClickListener {
//            if (item.id == null) return@setOnClickListener
//            orderItemUpdateStatus.onItemClickInfo(item.id, RequestStatus.ACCEPTED)
//        }
//        holder.btnCancelled.setOnClickListener {
//            if (item.id == null) return@setOnClickListener
//            orderItemUpdateStatus.onItemClickInfo(item.id, RequestStatus.CANCELLED)
//        }
    }

    override fun getItemCount(): Int = sellerOrderList.size
}