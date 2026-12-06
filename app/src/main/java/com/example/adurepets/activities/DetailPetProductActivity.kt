package com.example.adurepets.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.adapters.PetImageListAdapter
import com.example.adurepets.adapters.PetProductImageListAdapter
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import retrofit2.HttpException
import kotlin.toString

class DetailPetProductActivity : AppCompatActivity() {
    private lateinit var apiCall: ApiService
    private lateinit var noImg: ImageView
    private lateinit var petProductImages: RecyclerView
    private lateinit var petProductName: TextView
    private lateinit var petProductPrice: TextView
    private lateinit var petProductSupplyType: TextView
    private lateinit var petProductForPetTypes: TextView
    private lateinit var petProductDescription: TextView
    var petProductId = 0
    var petShopId = 0
    var stock = 0
    var quantity = 1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pet_product_detail)
        window.statusBarColor = "#8B5E3C".toColorInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        apiCall = RetrofitInstance.getApi(this)
        petProductId = intent.getIntExtra("petProductId", 0)
        val backBtn = findViewById<ImageButton>(R.id.backBtn)
        val plusBasketItem = findViewById<ImageButton>(R.id.plusBasketItem)
        val quantityText = findViewById<TextView>(R.id.quantityText)
        val minusBasketItem = findViewById<ImageButton>(R.id.minusBasketItem)
        val addBasketBtn = findViewById<MaterialButton>(R.id.addBasketBtn)
        val shopInfo = findViewById<MaterialCardView>(R.id.shopInfo)

        noImg = findViewById(R.id.noImg)
        petProductImages = findViewById(R.id.petProductImages)
        petProductName = findViewById(R.id.petProductName)
        petProductPrice = findViewById(R.id.petProductPrice)
        petProductSupplyType = findViewById(R.id.petProductSupplyType)
        petProductForPetTypes = findViewById(R.id.petProductForPetTypes)
        petProductDescription = findViewById(R.id.petProductDescription)

        backBtn.setOnClickListener {
            finish()
        }

        plusBasketItem.setOnClickListener {
            if (quantity < stock) {
                quantity++
                quantityText.text = quantity.toString()
            }
        }

        minusBasketItem.setOnClickListener {
            if (quantity > 1) {
                quantity--
                quantityText.text = quantity.toString()
            }
        }

        addBasketBtn.setOnClickListener {
            addBasketItem(petProductId, quantity)
        }

        shopInfo.setOnClickListener {
            if (petShopId == 0) return@setOnClickListener
            val intent = Intent(this, PetShopDetailActivity::class.java)
            intent.putExtra("petShopId", petShopId)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
        }

        loadPetProduct(petProductId)

    }

    fun loadPetProduct(petProductId: Int) {
        lifecycleScope.launch {
            try {
                val response = apiCall.getOnePetProduct(petProductId)
                Log.d("HUDfdsfds", response.body()!!.toString())
                if (response.isSuccessful) {
                    val product = response.body()

                    val response2 = apiCall.getPetProductImage(petProductId)

                    if (response2.isSuccessful) {
                        if (response2.body()!!.isEmpty()) {
                            noImg.visibility = View.VISIBLE
                        }

                        petProductImages.adapter = PetProductImageListAdapter(response2.body()!!)

                        val snapHelper = PagerSnapHelper()
                        snapHelper.attachToRecyclerView(petProductImages)

                        Log.d("PETDETAIL", response2.body().toString())
                    }


                    if (product != null) {
                        Log.d("PETDETAIL", product.toString())
                        if (product.petShopId != null) petShopId = product.petShopId
                        stock = product.stockQuantity ?: 0
                        petProductName.text = product.title
                        petProductPrice.text = "RM %.2f".format(product.price)
                        petProductSupplyType.text =
                            product.petSupplyType.toString()
                                .lowercase()
                                .replace("_", " ")
                                .replaceFirstChar { letter ->
                                    letter.uppercase()
                                }
                        petProductForPetTypes.text = product.forPetTypes
                        petProductDescription.text = product.description
                    }
                }
            } catch (e: HttpException) {

            } catch (e: Exception) {

            }
        }
    }

    fun addBasketItem(petProductId: Int, quantity: Int) {
        lifecycleScope.launch {
            try {
                if (quantity <= 0) return@launch
                val response = apiCall.addUserBasketItem(petProductId, mapOf("quantity" to quantity))
                if (response.isSuccessful) {
                    Log.d("Ddqwddewd", "DOnE")
                }
            } catch (e: HttpException) {
                Log.d("Ddqwddewd", "DOnE", e)

            } catch (e: Exception) {
                Log.d("Ddqwddewd", "DOnE", e)

            } finally {

            }
        }
    }

}