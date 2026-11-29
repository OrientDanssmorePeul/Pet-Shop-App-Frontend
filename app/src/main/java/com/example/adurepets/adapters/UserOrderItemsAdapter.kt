package com.example.adurepets.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.R
import com.example.adurepets.enums.ListingType
import com.example.adurepets.interfaces.PetItemIdListener
import com.example.adurepets.interfaces.PetProductItemIdListener
import com.example.adurepets.models.OrderItem
import com.google.android.material.card.MaterialCardView

class OrderItemHolder(itemView: View): RecyclerView.ViewHolder(itemView) {
    val orderItemCard: MaterialCardView = itemView.findViewById(R.id.petProductItemCard)
    val petImage: ImageView = itemView.findViewById(R.id.petProductImage)
    val petProductTitle: TextView = itemView.findViewById(R.id.petProductTitle)
    val petProductPrice: TextView = itemView.findViewById(R.id.petProductPrice)
    val petProductType: TextView = itemView.findViewById(R.id.petProductType)
    val petProductQuantity: TextView = itemView.findViewById(R.id.petProductQuantity)
    val petProductShopName: TextView = itemView.findViewById(R.id.petProductShopName)
}

class UserOrderItemsAdapter(private val orderItemList: List<OrderItem>, private val onClickToDetail: PetProductItemIdListener): RecyclerView.Adapter<OrderItemHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, position: Int): OrderItemHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_fragment_order_item, parent, false
        )
        return OrderItemHolder(view)
    }

    override fun onBindViewHolder(holder: OrderItemHolder, position: Int) {
        val item = orderItemList[position]

        val animation = AnimationUtils.loadAnimation(holder.itemView.context, R.anim.slide_in_left)
        animation.startOffset = position * 50L
        holder.itemView.startAnimation(animation)

        holder.petProductTitle.text = item.productTitle ?: "Unknown Product"
        holder.petProductPrice.text = String.format("RM %.2f", item.price ?: 0.0)
        holder.petProductType.text = "${
            item.petSupplyType ?: "Unknown"
        } • ${
            item.forPetTypes ?: "Unknown"
        }"
        holder.petProductQuantity.text = "Quantity: ${item.quantity}"


        holder.orderItemCard.setOnClickListener {
            onClickToDetail.onItemClickInfo(item.productId)
        }
    }

    override fun getItemCount(): Int = orderItemList.size
}