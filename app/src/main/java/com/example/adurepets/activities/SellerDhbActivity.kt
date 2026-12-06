package com.example.adurepets.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.SessionManager
import com.example.adurepets.fragments.fg_dashboard.SellerHistoryFragment
import com.example.adurepets.fragments.fg_dashboard.SellerOrdersFragment
import com.example.adurepets.fragments.fg_dashboard.SellerPetProductsFragment
import com.example.adurepets.fragments.fg_dashboard.SellerPetsFragment
import com.example.adurepets.fragments.fg_dashboard.SellerSettingFragment
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.util.Locale

class SellerDhbActivity : AppCompatActivity() {
    private lateinit var sessionManager: SessionManager
    private lateinit var apiCall: ApiService
    private lateinit var availablePetsText: TextView
    private lateinit var totalProductsText: TextView
    private lateinit var totalSalesText: TextView
    private lateinit var totalCustomerOrdersText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_seller_dhb)
        window.statusBarColor = "#4C9A92".toColorInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            WindowInsetsCompat.CONSUMED
        }
        sessionManager = SessionManager(this)
        apiCall = RetrofitInstance.getApi(this)

        if (sessionManager.getToken() == null || !sessionManager.isSeller()) {
            startActivity(Intent(this, IntroductionActivity::class.java))
            finish()
            return
        }

        availablePetsText = findViewById(R.id.availablePets)
        totalProductsText = findViewById(R.id.totalProducts)
        totalSalesText = findViewById(R.id.totalSales)
        totalCustomerOrdersText = findViewById(R.id.totalCustomerOrders)
        getSellerDhbData()

        if (sessionManager.getToken() == null || !sessionManager.isSeller()) {
            val intent = Intent(this, IntroductionActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        val sellerCardInfo = findViewById<LinearLayout>(R.id.sellerCardInfo)
        val sellerPetsCardBtn = findViewById<LinearLayout>(R.id.sellerPetsCardBtn)
        val sellerProductInventoryBtn = findViewById<LinearLayout>(R.id.sellerProductInventoryBtn)
//        val sellerPetsRequestedBtn = findViewById<LinearLayout>(R.id.sellerPetsRequestedBtn)
        val sellerPlacedOrderBtn = findViewById<LinearLayout>(R.id.sellerPlacedOrderBtn)


        sellerCardInfo.setOnClickListener {
            if (supportFragmentManager.findFragmentByTag("SellerSetting") != null) return@setOnClickListener
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, SellerSettingFragment(), "SellerSetting")
                .addToBackStack("SellerSetting")
                .commit()
        }

        sellerPetsCardBtn.setOnClickListener {
            if (supportFragmentManager.findFragmentByTag("SellersPets") != null) return@setOnClickListener
            SellerPetsFragment().show(
                supportFragmentManager,
                "SellersPets"
            )
        }

        sellerProductInventoryBtn.setOnClickListener {
            if (supportFragmentManager.findFragmentByTag("SellerPetProducts") != null)return@setOnClickListener
            SellerPetProductsFragment().show(
                supportFragmentManager,
                "SellerPetProducts"
            )
        }

//        sellerPetsRequestedBtn.setOnClickListener {
//            if (supportFragmentManager.findFragmentByTag("SellerOrders") != null) return@setOnClickListener
//            SellerOrdersFragment().show(
//                supportFragmentManager,
//                "SellerOrders"
//            )
//        }

        sellerPlacedOrderBtn.setOnClickListener {
            if (supportFragmentManager.findFragmentByTag("CustomerOrders") != null) return@setOnClickListener
            SellerHistoryFragment().show(
                supportFragmentManager,
                "CustomerOrders"
            )
        }
    }

    override fun onResume() {
        super.onResume()
        if (::apiCall.isInitialized && sessionManager.isSeller()) {
            getSellerDhbData()
        }
    }

    private fun getSellerDhbData() {
        lifecycleScope.launch {
            try {
                val response = apiCall.sellerDhbData()
                if (response.isSuccessful) {
                    response.body()?.let {
                        availablePetsText.text = it.availablePets.toString()
                        totalProductsText.text = it.totalPetProducts.toString()
                        totalCustomerOrdersText.text = it.totalCustomerOrders.toString()
                        totalSalesText.text = String.format(Locale.US, "RM %,.2f", it.totalSales)
                    }
                }
            } catch (e: HttpException) {
                Log.d("EEEEEEE", "NJNJ", e)
            } catch (e: Exception) {

                Log.d("EEEEEEE", "NJNJ", e)
            }
        }
    }

}