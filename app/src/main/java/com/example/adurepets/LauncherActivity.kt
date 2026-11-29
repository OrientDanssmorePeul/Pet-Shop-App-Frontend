package com.example.adurepets.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.SessionManager
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LauncherActivity : AppCompatActivity() {

    private lateinit var apiCall: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        apiCall = RetrofitInstance.getApi(this)
        val sessionManager = SessionManager(this)

        val destination = when {
            sessionManager.isUser() -> {
                MainActivity::class.java
            }
            sessionManager.isSeller() -> {
                SellerDhbActivity::class.java
            }
            else -> {
                IntroductionActivity::class.java
            }
        }
        startActivity(Intent(this, destination))
        finish()
    }
}