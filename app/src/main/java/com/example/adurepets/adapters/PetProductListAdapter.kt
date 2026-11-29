package com.example.adurepets.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.interfaces.PetProductItemIdListener
import com.example.adurepets.models.Pet
import com.example.adurepets.models.PetProduct
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import kotlin.toString

class PetProductHolder(itemView: View): RecyclerView.ViewHolder(itemView) {
    val petProductCard: LinearLayout = itemView.findViewById(R.id.petProductCard)
    val petProductImage: ImageView = itemView.findViewById(R.id.petProductImage)
    val petProductTitle: TextView = itemView.findViewById(R.id.petProductTitle)
    val petProductSupplyType: TextView = itemView.findViewById(R.id.petProductSupplyType)
    val petProductPrice: TextView = itemView.findViewById(R.id.petProductPrice)
}

class PetProductListAdapter(petProductList: List<PetProduct> = emptyList(),
                            private val onClickToDetail: PetProductItemIdListener,
                            private val lifecycleScope: CoroutineScope): RecyclerView.Adapter<PetProductHolder>() {

    private val data: MutableList<PetProduct> = petProductList.toMutableList()

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): PetProductHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fragment_pet_product_card, parent, false)
        return PetProductHolder(view)
    }

    override fun onBindViewHolder(holder: PetProductHolder, position: Int) {
        val petProduct = data[position]

        holder.petProductTitle.text = petProduct.title
        holder.petProductPrice.text = "RM %.2f".format(petProduct.price ?: 0.0)
        holder.petProductSupplyType.text =
            petProduct.petSupplyType.toString()
                .lowercase()
                .replace("_", " ")
                .replaceFirstChar { letter ->
                    letter.uppercase()
                }

        holder.petProductCard.setOnClickListener {
            onClickToDetail.onItemClickInfo(petProduct.id)
        }

        lifecycleScope.launch {
            if (petProduct.petProductImageId == null) {
                holder.petProductImage.setImageResource(R.drawable.image_not_provided)
                return@launch
            }
            try {
                Glide.with(holder.itemView.context)
                    .asBitmap()
                    .load("${RetrofitInstance.BASE_URL}petProduct/productImagesOne/${petProduct.petProductImageId}")
                    .into(holder.petProductImage)

            } catch (e: HttpException) {
                Log.d("IMAGE ERROR", "BACKEND ERROR", e)
            } catch (e: Exception) {
                Log.d("IMAGE ERROR", "CODE ERROR", e)
            }
        }
    }

    fun updateData(newData: List<PetProduct>) {
        val positionStart = data.size
        data.addAll(newData)
        notifyItemRangeInserted(positionStart, newData.size)
    }

    fun clearData() {
        data.clear()
        notifyDataSetChanged()
    }


    override fun getItemCount(): Int = data.size
}