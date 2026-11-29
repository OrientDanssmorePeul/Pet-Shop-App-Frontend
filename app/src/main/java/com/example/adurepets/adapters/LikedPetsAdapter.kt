package com.example.adurepets.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.enums.AnimalType
import com.example.adurepets.enums.Gender
import com.example.adurepets.interfaces.PetItemIdListener
import com.example.adurepets.models.LikedPetResponse
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import kotlin.random.Random
import kotlin.random.nextInt

class LikedPetHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val likedItem = itemView.findViewById<MaterialCardView>(R.id.likedItem)
    val petImage: ImageView = itemView.findViewById(R.id.petImage)
    val petGenderIndicator: ImageView = itemView.findViewById(R.id.petGenderIndicator)
    val petNameLiked: TextView = itemView.findViewById(R.id.petNameLiked)
    val petBreedLiked: TextView = itemView.findViewById(R.id.petBreedLiked)

    val petBtnUnlike: ImageButton = itemView.findViewById(R.id.btnUnlike)
}

class LikedPetsAdapter(private val basketList: List<LikedPetResponse>,
                       private val onClickToDetail: PetItemIdListener,
                       private val lifecycleScope: CoroutineScope) : RecyclerView.Adapter<LikedPetHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): LikedPetHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_fragment_liked_card_phc, parent, false
        )
        return LikedPetHolder(view)
    }

    override fun onBindViewHolder(holder: LikedPetHolder, position: Int) {

        val heightRangeDp = 100..220
        val heightDp = Random(position.toLong()).nextInt(heightRangeDp)
        val heightPx = (holder.itemView.resources.displayMetrics.density * heightDp).toInt()

        holder.petImage.updateLayoutParams<ViewGroup.LayoutParams> {
            height = heightPx
        }
        val data = basketList[position].petInformation
        holder.petNameLiked.text = data.name
        holder.petBreedLiked.text = data.breed

        when(data.gender){
            Gender.FEMALE -> {
                holder.petGenderIndicator.setImageResource(R.drawable.ic_female)
            }
            Gender.MALE -> {
                holder.petGenderIndicator.setImageResource(R.drawable.ic_male)
                holder.petGenderIndicator.layoutParams.width = (19 * holder.itemView.resources.displayMetrics.density).toInt()
                holder.petGenderIndicator.layoutParams.height = (19 * holder.itemView.resources.displayMetrics.density).toInt()
            }
            null -> {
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
                    .into(holder.petImage)

            } catch (e: HttpException) {
                Log.d("IMAGE ERROR", "BACKEND ERROR", e)
            } catch (e: Exception) {
                Log.d("IMAGE ERROR", "CODE ERROR", e)
            }
        }

        holder.likedItem.setOnClickListener {
            onClickToDetail.onItemClickInfo(data.id)
        }
        holder.petBtnUnlike.setOnClickListener {
            onClickToDetail.onItemClickUnLike(basketList[position].likedPetId)
        }
    }

    override fun getItemCount(): Int = basketList.size
}