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
import java.io.ByteArrayInputStream
import java.util.Base64

class PetImageItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val petImage: ImageView = itemView.findViewById(R.id.petImage)
}

class PetImageListAdapter(private val imageList: List<PetImage>): RecyclerView.Adapter<PetImageItemHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, p1: Int): PetImageItemHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_fragment_pet_image_card_dtl, parent, false
        )
        return PetImageItemHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: PetImageItemHolder, position: Int) {
        val item = imageList[position]
        val bytesImageDecoded: ByteArray? = Base64.getDecoder().decode(item.imageData)
        val byteArrayInputStream = ByteArrayInputStream(bytesImageDecoded)
        val bitmap = BitmapFactory.decodeStream(byteArrayInputStream)

        holder.petImage.setImageBitmap(bitmap)
    }

    override fun getItemCount(): Int = imageList.size
}