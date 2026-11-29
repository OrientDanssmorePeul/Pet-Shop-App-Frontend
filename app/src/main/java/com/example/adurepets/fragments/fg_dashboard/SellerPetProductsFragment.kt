package com.example.adurepets.fragments.fg_dashboard

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.toColorInt
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.activities.NewPetProductActivity
import com.example.adurepets.activities.UpdatePetProductActivity
import com.example.adurepets.adapters.PetProductListAdapter
import com.example.adurepets.adapters.SellerPetProductListAdapter
import com.example.adurepets.interfaces.PetProductItemIdListener
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch
import retrofit2.HttpException

class SellerPetProductsFragment: DialogFragment(R.layout.fragment_inventory) {

    private lateinit var apiCall: ApiService
    private lateinit var productInventoryRecyclerView: RecyclerView
    private lateinit var productCountText: TextView
    private lateinit var lowStockCount: TextView
    private lateinit var productAdapter: SellerPetProductListAdapter
    private val LOWTHRESHOLD = 4
    private val MEDIUMTHRESHOLD = 8

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        apiCall = RetrofitInstance.getApi(requireContext())
        val newPetProductBtn: FloatingActionButton = view.findViewById(R.id.newPetProductBtn)

        productInventoryRecyclerView = view.findViewById(R.id.productInventoryRecyclerView)
        productCountText = view.findViewById(R.id.productCountText)
        lowStockCount = view.findViewById(R.id.lowStockCount)

        productAdapter = SellerPetProductListAdapter(object : PetProductItemIdListener {
            override fun onItemClickInfo(petProductId: Int?, toDelete: Boolean) {
                val intent = Intent(requireActivity(), UpdatePetProductActivity::class.java)
                intent.putExtra("petProductId", petProductId)
                startActivity(intent)
            }
        })
        productInventoryRecyclerView.adapter = productAdapter

        newPetProductBtn.setOnClickListener {
            startActivity(Intent(requireActivity(), NewPetProductActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (view != null) loadPetProduct()
    }

    fun loadPetProduct() {
        lifecycleScope.launch {
            try {
                val response = apiCall.sellersPetProducts()
                if (response.isSuccessful) {
                    val products = response.body().orEmpty()
                    bindCounts(products.size, products.sumOf { it.stockQuantity ?: 0 })
                    productAdapter.submit(products)
                }
            } catch (e: HttpException) {
                Log.d("SellerProducts", "HTTP error", e)
            } catch (e: Exception) {
                Log.d("SellerProducts", "Load error", e)
            }
        }
    }

    private fun bindCounts(totalProducts: Int, totalUnits: Int) {
        productCountText.text = if (totalProducts == 1) "1 Product" else "$totalProducts Products"
        lowStockCount.text = "$totalUnits In Stock"

        val (bg, fg) = when {
            totalUnits <= LOWTHRESHOLD    -> "#FBE0DD" to "#B3372F"
            totalUnits <= MEDIUMTHRESHOLD -> "#FBE3A1" to "#7A4F1F"
            else                           -> "#CDEBC5" to "#25602B"
        }
        lowStockCount.backgroundTintList = ColorStateList.valueOf(bg.toColorInt())
        lowStockCount.setTextColor(fg.toColorInt())
    }


}