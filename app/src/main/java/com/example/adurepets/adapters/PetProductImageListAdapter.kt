package com.example.adurepets.adapters

import android.graphics.BitmapFactory
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.R
import com.example.adurepets.models.PetImage
import com.example.adurepets.models.PetProductImage
import java.io.ByteArrayInputStream
import java.util.Base64

class PetProductImageItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val petProductImage: ImageView = itemView.findViewById(R.id.petImage)
}


class PetProductImageListAdapter(private val imageList: List<PetProductImage>): RecyclerView.Adapter<PetProductImageItemHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, p1: Int): PetProductImageItemHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_fragment_pet_image_card_dtl, parent, false
        )
        return PetProductImageItemHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: PetProductImageItemHolder, position: Int) {
        val item = imageList[position]
        val bytesImageDecoded: ByteArray? = Base64.getDecoder().decode(item.imageData)
        val byteArrayInputStream = ByteArrayInputStream(bytesImageDecoded)
        val bitmap = BitmapFactory.decodeStream(byteArrayInputStream)

        holder.petProductImage.setImageBitmap(bitmap)
    }

    override fun getItemCount(): Int = imageList.size
}