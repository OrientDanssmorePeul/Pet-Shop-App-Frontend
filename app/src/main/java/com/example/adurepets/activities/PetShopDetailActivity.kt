package com.example.adurepets.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.adapters.PetListAdapter
import com.example.adurepets.adapters.PetProductListAdapter
import com.example.adurepets.adapters.ShopPagerAdapter
import com.example.adurepets.interfaces.PetItemIdListener
import com.example.adurepets.interfaces.PetProductItemIdListener
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch
import retrofit2.HttpException

class PetShopDetailActivity : AppCompatActivity() {

    private lateinit var apiCall: ApiService
    private var petShopId = 0
    private lateinit var productAdapter: PetProductListAdapter
    private lateinit var petAdapter: PetListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pet_shop_detail)
        window.statusBarColor = "#8B5E3C".toColorInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        apiCall = RetrofitInstance.getApi(this)
        petShopId = intent.getIntExtra("petShopId", 0)

        productAdapter = PetProductListAdapter(emptyList(), object : PetProductItemIdListener {
            override fun onItemClickInfo(petProductId: Int?, toDelete: Boolean) {
                startActivity(
                    Intent(this@PetShopDetailActivity, DetailPetProductActivity::class.java)
                        .putExtra("petProductId", petProductId)
                )
            }
        }, lifecycleScope)

        petAdapter = PetListAdapter(emptyList(), object : PetItemIdListener {
            override fun onItemClickInfo(petId: Int?) {
                startActivity(
                    Intent(this@PetShopDetailActivity, DetailPetActivity::class.java)
                        .putExtra("petId", petId)
                )
            }

            override fun onItemClickUnLike(petId: Int?, unLike: Boolean) {}
        }, lifecycleScope)

        val pager = findViewById<ViewPager2>(R.id.shopPager)
        pager.adapter = ShopPagerAdapter(listOf(productAdapter, petAdapter))

        TabLayoutMediator(findViewById(R.id.shopTabs), pager) { tab, position ->
            tab.text = if (position == 0) "Pet Products" else "Pets"
        }.attach()

        findViewById<ImageButton>(R.id.shopBackButton).setOnClickListener { finish() }

        loadPetShop()
        loadProducts()
        loadPets()
    }

    private fun loadPetShop() {
        lifecycleScope.launch {
            try {
                val response = apiCall.getShopInfo(petShopId)
                if (response.isSuccessful) {
                    response.body()?.let { shop ->
                        findViewById<TextView>(R.id.shopName).text = shop.name.orEmpty()
                        findViewById<TextView>(R.id.shopLocation).text = shop.location.orEmpty()
                        findViewById<TextView>(R.id.shopDescription).text = shop.shopDescription.orEmpty()
                    }
                } else {
                    Log.d("PetShopDetail", "Load shop failed: ${response.code()}")
                }
            } catch (e: HttpException) {
                Log.d("PetShopDetail", "Load shop HTTP error", e)
            } catch (e: Exception) {
                Log.d("PetShopDetail", "Load shop error", e)
            }
        }
    }

    private fun loadProducts() {
        lifecycleScope.launch {
            try {
                val response = apiCall.getShopPetProducts(petShopId)
                if (response.isSuccessful) {
                    productAdapter.clearData()
                    productAdapter.updateData(response.body().orEmpty())
                } else {
                    Log.d("PetShopDetail", "Load products failed: ${response.code()}")
                }
            } catch (e: HttpException) {
                Log.d("PetShopDetail", "Load products HTTP error", e)
            } catch (e: Exception) {
                Log.d("PetShopDetail", "Load products error", e)
            }
        }
    }

    private fun loadPets() {
        lifecycleScope.launch {
            try {
                val response = apiCall.getShopPets(petShopId)
                if (response.isSuccessful) {
                    petAdapter.clearData()
                    petAdapter.updateData(response.body().orEmpty())
                } else {
                    Log.d("PetShopDetail", "Load pets failed: ${response.code()}")
                }
            } catch (e: HttpException) {
                Log.d("PetShopDetail", "Load pets HTTP error", e)
            } catch (e: Exception) {
                Log.d("PetShopDetail", "Load pets error", e)
            }
        }
    }
}
