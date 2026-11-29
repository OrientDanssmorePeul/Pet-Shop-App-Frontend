package com.example.adurepets.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.interfaces.PetItemIdListener
import com.example.adurepets.models.Pet
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import retrofit2.HttpException

class SellerPetItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

    val sellerPetItem = itemView.findViewById<View>(R.id.sellerPetItem)

    val sellerPetImage = itemView.findViewById<ImageView>(R.id.sellerPetImage)
    val sellerPetName = itemView.findViewById<TextView>(R.id.sellerPetName)
    val sellerPetBreed = itemView.findViewById<TextView>(R.id.sellerPetBreed)
    val sellerPetAnimalType = itemView.findViewById<TextView>(R.id.sellerPetAnimalType)
    val sellerPetGender = itemView.findViewById<TextView>(R.id.sellerPetGender)
    val sellerPetPrice = itemView.findViewById<TextView>(R.id.sellerPetPrice)
    val sellerPetListingType = itemView.findViewById<TextView>(R.id.sellerPetListingType)

}

class SellerPetListAdapter(
    private val onClickToUpdate: PetItemIdListener
) : RecyclerView.Adapter<SellerPetItemHolder>() {

    private val items = mutableListOf<Pet>()

    fun submit(newItems: List<Pet>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SellerPetItemHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fragment_seller_pet_data_row, parent, false)
        return SellerPetItemHolder(view)
    }

    override fun onBindViewHolder(holder: SellerPetItemHolder, position: Int) {
        val pet = items[position]
        holder.sellerPetName.text = pet.name
        holder.sellerPetBreed.text = pet.breed
        holder.sellerPetAnimalType.text = pet.animalType.toString()
        holder.sellerPetGender.text = pet.gender.toString()
        holder.sellerPetPrice.text = String.format("RM %.2f", pet.price)
        holder.sellerPetListingType.text = pet.listType.toString()

        holder.sellerPetItem.setOnClickListener {
            onClickToUpdate.onItemClickInfo(pet.id)
        }

        if (pet.displayImage == null) {
            holder.sellerPetImage.setImageResource(R.drawable.image_not_provided)
        } else {
            Glide.with(holder.itemView.context)
                .asBitmap()
                .load("${RetrofitInstance.BASE_URL}pets/petImagesOne/${pet.displayImage}")
                .transform(RoundedCorners(25))
                .into(holder.sellerPetImage)
        }
    }

    override fun getItemCount(): Int = items.size
}