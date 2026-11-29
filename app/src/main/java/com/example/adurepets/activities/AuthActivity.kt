package com.example.adurepets.activities

import android.graphics.Color
import android.os.Bundle
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.adurepets.R
import com.example.adurepets.fragments.fg_auth.LoginFragment
import com.example.adurepets.fragments.fg_auth.SellerLoginFragment

class AuthActivity : AppCompatActivity() {
    private lateinit var authScreen: FrameLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.TRANSPARENT
        enableEdgeToEdge()
        setContentView(R.layout.activity_auth)
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.isAppearanceLightStatusBars = false

        authScreen = findViewById(R.id.authFrame)
        val value = intent.getStringExtra("auth")

        if (value == "userAuth" || value.isNullOrEmpty()) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.authFrame, LoginFragment())
                .commit()
        } else if (value == "sellerAuth") {
            supportFragmentManager.beginTransaction()
                .replace(R.id.authFrame, SellerLoginFragment())
                .commit()
        }

    }
}