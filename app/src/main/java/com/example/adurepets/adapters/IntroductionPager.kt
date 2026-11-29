package com.example.adurepets.adapters

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.R
import com.example.adurepets.activities.AuthActivity
import com.google.android.material.button.MaterialButton
import androidx.core.graphics.toColorInt

data class SlideInfo(
    val image: Int,
    val title: String,
    val description: String,
    val buttonText: String,
    @ColorInt val buttonColor: Int = "#C67D08".toColorInt(),
    @ColorInt val titleColor: Int = buttonColor
)

class IntroViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    val icon: ImageView = view.findViewById(R.id.slide_icon)
    val title: TextView = view.findViewById(R.id.slide_title)
    val description: TextView = view.findViewById(R.id.slide_description)
    val button: MaterialButton = view.findViewById(R.id.slide_button)
}

class IntroductionPager(
    private val slides: List<SlideInfo>,
    private val activity: Activity
) : RecyclerView.Adapter<IntroViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IntroViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fragment_introduction, parent, false)
        return IntroViewHolder(view)
    }

    override fun onBindViewHolder(holder: IntroViewHolder, position: Int) {
        val currentSlide = slides[position]
        holder.title.text = currentSlide.title
        holder.title.setTextColor(currentSlide.titleColor)
        holder.description.text = currentSlide.description
        holder.icon.setImageResource(currentSlide.image)

        holder.button.text = currentSlide.buttonText
        holder.button.backgroundTintList = ColorStateList.valueOf(currentSlide.buttonColor)

        holder.button.setOnClickListener {
            when (position) {
                0 -> {
                    val intent = Intent(activity, AuthActivity::class.java)
                    intent.putExtra("auth", "userAuth")
                    activity.startActivity(intent)
                }

                1 -> {
                    val intent = Intent(activity, AuthActivity::class.java)
                    intent.putExtra("auth", "sellerAuth")
                    activity.startActivity(intent)
                }
            }
        }
    }

    override fun getItemCount(): Int = slides.size
}