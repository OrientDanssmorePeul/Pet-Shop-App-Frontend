package com.example.adurepets.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.interfaces.BasketItemListener
import com.example.adurepets.interfaces.PetProductItemIdListener
import com.example.adurepets.models.BasketItemResponse
import com.example.adurepets.models.LikedPetResponse
import com.example.adurepets.models.PetProduct
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import retrofit2.HttpException

class BasketItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val basketItemCard = itemView.findViewById<MaterialCardView>(R.id.basketItemCard)
    val basketProductImage = itemView.findViewById<ImageView>(R.id.basketProductImage)
    val basketProductName = itemView.findViewById<TextView>(R.id.basketProductName)
    val basketShopName = itemView.findViewById<TextView>(R.id.basketShopName)
    val minusBasketItem = itemView.findViewById<ImageButton>(R.id.minusBasketItem)
    val basketQuantityText = itemView.findViewById<TextView>(R.id.basketQuantityText)
    val plusBasketItem = itemView.findViewById<ImageButton>(R.id.plusBasketItem)
    val basketSubtotal = itemView.findViewById<TextView>(R.id.basketSubtotal)
    val deleteBasketItemBtn = itemView.findViewById<ImageButton>(R.id.deleteBasketItemBtn)

    val saveQuantityBtn = itemView.findViewById<MaterialButton>(R.id.saveQuantityBtn)
}


class BasketItemAdapter(private val basketList: List<BasketItemResponse>,
                        private val onClickToDetail: PetProductItemIdListener,
                        private val onClickUpdateBasket: BasketItemListener,
                        private val lifecycleScope: CoroutineScope
) : RecyclerView.Adapter<BasketItemHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, position: Int): BasketItemHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fragment_basket_item_pet_product, parent, false)

        return BasketItemHolder(view)
    }

    override fun onBindViewHolder(holder: BasketItemHolder, position: Int) {
        val basketItem = basketList[position]
        val product = basketItem.productInformation
        holder.basketProductName.text = product.title ?: "Unknown Product"
        holder.basketQuantityText.text = basketItem.quantity.toString()
        val subtotal = (product.price ?: 0.0) * basketItem.quantity
        holder.basketSubtotal.text = "RM %.2f".format(subtotal)
        holder.saveQuantityBtn.visibility = View.GONE

        holder.basketItemCard.setOnClickListener {
            onClickToDetail.onItemClickInfo(product.id!!)
        }
        holder.deleteBasketItemBtn.setOnClickListener {
            onClickToDetail.onItemClickInfo(basketItem.basketItemId, true)
        }
        holder.saveQuantityBtn.setOnClickListener {
            val quantity = holder.basketQuantityText.text.toString().toIntOrNull()

            if (quantity != null && quantity > 0) {
                onClickUpdateBasket.onBasketItemQuantitySave(basketItem.basketItemId, quantity)
                holder.saveQuantityBtn.visibility = View.GONE
            }
        }

        val maxStock = (product.stockQuantity ?: 0).coerceAtLeast(1)

        holder.plusBasketItem.setOnClickListener {
            val currentQty = holder.basketQuantityText.text.toString().toIntOrNull() ?: 1
            if (currentQty >= maxStock) return@setOnClickListener

            val newQuantity = currentQty + 1
            holder.basketQuantityText.text = newQuantity.toString()
            holder.basketSubtotal.text = "RM %.2f".format((product.price ?: 0.0) * newQuantity)
            holder.saveQuantityBtn.visibility =
                if (newQuantity != basketItem.quantity) View.VISIBLE else View.GONE
        }
        holder.minusBasketItem.setOnClickListener {
            val quantity = holder.basketQuantityText.text.toString().toIntOrNull() ?: 1
            val newQuantity = quantity - 1
            if (newQuantity <= 0) return@setOnClickListener
            holder.basketQuantityText.setText(newQuantity.toString())
            holder.basketSubtotal.text = "RM %.2f".format((product.price ?: 0.0) * newQuantity)
            holder.saveQuantityBtn.visibility = View.VISIBLE
            if (newQuantity != basketItem.quantity) {
                holder.saveQuantityBtn.visibility = View.VISIBLE
            } else {
                holder.saveQuantityBtn.visibility = View.GONE
            }
        }

        lifecycleScope.launch {
            if (basketItem.productInformation.petProductImageId == null) {
                holder.basketProductImage.setImageResource(R.drawable.image_not_provided)
                return@launch
            }
            try {
                Glide.with(holder.itemView.context)
                    .asBitmap()
                    .load("${RetrofitInstance.BASE_URL}petProduct/productImagesOne/${basketItem.productInformation.petProductImageId}")
                    .into(holder.basketProductImage)

            } catch (e: HttpException) {
                Log.d("IMAGE ERROR", "BACKEND ERROR", e)
            } catch (e: Exception) {
                Log.d("IMAGE ERROR", "CODE ERROR", e)
            }
        }
    }

    override fun getItemCount() = basketList.size

}