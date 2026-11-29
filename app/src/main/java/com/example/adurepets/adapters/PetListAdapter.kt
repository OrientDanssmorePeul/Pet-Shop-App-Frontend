package com.example.adurepets.adapters

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.enums.Gender
import com.example.adurepets.interfaces.PetItemIdListener
import com.example.adurepets.models.Pet
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import retrofit2.HttpException


class PetItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

    val petCardItem: LinearLayout = itemView.findViewById(R.id.petCardItem)
    val petImage: ImageView = itemView.findViewById(R.id.petImage)
    val petBreed: TextView = itemView.findViewById(R.id.petBreedShp)
    val petAnimalType: TextView = itemView.findViewById(R.id.petAnimalType)
    val petGender: TextView = itemView.findViewById(R.id.petGender)
    val petGenderIndicator: ImageView = itemView.findViewById(R.id.petGenderIndicator)
    val petListType: TextView = itemView.findViewById(R.id.petListType)
    val petPrice: TextView = itemView.findViewById(R.id.petPriceShp)
}


class PetListAdapter(petList: List<Pet> = emptyList(),
                     private val onClickToDetail: PetItemIdListener,
                     private val lifecycleScope: CoroutineScope): RecyclerView.Adapter<PetItemHolder>() {

    private val data: MutableList<Pet> = petList.toMutableList()

    override fun onCreateViewHolder(parent: ViewGroup, p1: Int): PetItemHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_fragment_pet_card_shp, parent, false
        )
        return PetItemHolder(view)
    }

    override fun onBindViewHolder(holder: PetItemHolder, position: Int) {
        val data = data[position]
        holder.petBreed.text = data.breed
        data.price?.let {
            if (it > 0.0) {
                holder.petPrice.text = "RM %.2f".format(data.price)
            } else {
                holder.petPrice.visibility = View.GONE
            }
        }
        holder.petListType.text =
            data.listType
                .toString()
                .lowercase()
                .replace("for_", "")
                .replaceFirstChar { letter ->
                    letter.uppercase()
                }
        holder.petAnimalType.text =
            data.animalType
                .toString()
                .lowercase()
                .replace("_", " ")
                .replaceFirstChar { letter ->
                    letter.uppercase()
                }
        holder.petGender.text =
            data.gender
                .toString()
                .lowercase()
                .replaceFirstChar { letter ->
                    letter.uppercase()
                }
        when(data.gender){
            Gender.FEMALE -> {
                holder.petGender.setTextColor("#F06292".toColorInt())
                holder.petGenderIndicator.setImageResource(R.drawable.ic_female)
            }
            Gender.MALE -> {
                holder.petGender.setTextColor("#4A90E2".toColorInt())
                holder.petGenderIndicator.setImageResource(R.drawable.ic_male)
                holder.petGenderIndicator.layoutParams.width = (19 * holder.itemView.resources.displayMetrics.density).toInt()
                holder.petGenderIndicator.layoutParams.height = (19 * holder.itemView.resources.displayMetrics.density).toInt()
            }
            null -> {
                holder.petGender.setTextColor(Color.BLACK)
                holder.petGenderIndicator.setImageResource(R.drawable.icons8_loading_48_apng)
            }
        }
        lifecycleScope.launch {
            if (data.displayImage == null) {
                holder.petImage.setImageResource(R.drawable.image_not_provided)
                return@launch
            }
            try {
                Glide.with(holder.itemView.context)
                    .asBitmap()
                    .load("${RetrofitInstance.BASE_URL}pets/petImagesOne/${data.displayImage}")
                    .transform(RoundedCorners(25))
                    .into(holder.petImage)

            } catch (e: HttpException) {
                Log.d("IMAGE ERROR", "BACKEND ERROR", e)
            } catch (e: Exception) {
                Log.d("IMAGE ERROR", "CODE ERROR", e)
            }
        }
        holder.petCardItem.setOnClickListener {
            onClickToDetail.onItemClickInfo(data.id)
        }
    }

    fun updateData(newData: List<Pet>) {
        val positionStart = data.size
        data.addAll(newData)
        notifyItemRangeInserted(positionStart, newData.size)
    }

    fun clearData() {
        data.clear()
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int  = data.size
}