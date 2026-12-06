package com.example.adurepets.activities

import android.graphics.Color
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.adurepets.R
import com.example.adurepets.adapters.IntroductionPager
import com.example.adurepets.adapters.SlideInfo
import androidx.core.graphics.toColorInt

class IntroductionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_introduction)
        window.statusBarColor = "#000000".toColorInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val introductionViewPager: ViewPager2 = findViewById(R.id.introductionViewPager)
        val slides = listOf(
            SlideInfo(
                image = R.drawable.login_introduce_pet_img,
                title = "Looking for a pet?",
                description = "Log in as a user to browse pets and find your new companion.",
                buttonText = "Continue As User",
                buttonColor = "#C67D08".toColorInt(),
                titleColor = "#C67D08".toColorInt()
            ),
            SlideInfo(
                image = R.drawable.seller_login_introduce_pet_img,
                title = "Open Your Pet Store",
                description = "Create your store, showcase your pets, and connect with loving pet owners.",
                buttonText = "Continue As Seller",
                buttonColor = "#4D9696".toColorInt(),
                titleColor = "#4D9696".toColorInt()
            )
        )
        introductionViewPager.adapter = IntroductionPager(slides, this)
        introductionViewPager.setPageTransformer { page, position ->

            page.alpha = 1 - kotlin.math.abs(position) * 0.5f

            val scale = 0.85f + (1 - kotlin.math.abs(position)) * 0.15f
            page.scaleX = scale
            page.scaleY = scale
        }
    }
}