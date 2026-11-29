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
import com.example.adurepets.models.PetProduct
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {

    val sellerProductItem: LinearLayout = view.findViewById(R.id.sellerProductItem)
    val productImage: ImageView = view.findViewById(R.id.sellerProductImage)
    val productTitle: TextView = view.findViewById(R.id.sellerProductTitle)
    val productType: TextView = view.findViewById(R.id.sellerProductType)
    val productPetTypes: TextView = view.findViewById(R.id.sellerProductPetTypes)
    val productStock: TextView = view.findViewById(R.id.sellerProductStock)
    val productPrice: TextView = view.findViewById(R.id.sellerProductPrice)
}
class SellerPetProductListAdapter(
    private val petProductItemIdListener: PetProductItemIdListener
) : RecyclerView.Adapter<ProductViewHolder>() {

    private val items = mutableListOf<PetProduct>()

    fun submit(newItems: List<PetProduct>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fragment_seller_pet_product_data, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = items[position]

        holder.productTitle.text = product.title ?: "Untitled Product"
        holder.productType.text =
            product.petSupplyType?.name
                ?.replace("_", " ")
                ?.lowercase()
                ?.replaceFirstChar { it.uppercase() }
                ?: "Unknown Category"
        holder.productPetTypes.text = product.forPetTypes ?: "All Pets"
        holder.productStock.text = "Stock: ${product.stockQuantity ?: 0}"
        holder.productPrice.text = "RM %.2f".format(product.price ?: 0.0)

        holder.productImage.setImageResource(R.drawable.image_not_provided)
        product.petProductImageId?.let { imageId ->
            Glide.with(holder.itemView.context)
                .asBitmap()
                .load("${RetrofitInstance.BASE_URL}petProduct/productImagesOne/$imageId")
                .into(holder.productImage)
        }

        holder.sellerProductItem.setOnClickListener {
            petProductItemIdListener.onItemClickInfo(product.id, false)
        }
    }

    override fun getItemCount(): Int = items.size
}