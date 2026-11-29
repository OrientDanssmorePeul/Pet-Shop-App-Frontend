package com.example.adurepets.fragments.fg_main

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.graphics.drawable.toDrawable
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.activities.DetailPetProductActivity
import com.example.adurepets.adapters.BasketItemAdapter
import com.example.adurepets.interfaces.BasketItemListener
import com.example.adurepets.interfaces.PetProductItemIdListener
import com.example.adurepets.models.BasketItemResponse
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheet.Builder
import com.stripe.android.paymentsheet.PaymentSheetResult
import kotlinx.coroutines.launch
import okhttp3.internal.notify
import retrofit2.HttpException


class BasketFragment: DialogFragment(R.layout.fragment_basket) {
    private lateinit var apiCall : ApiService
    private lateinit var paymentSheet: PaymentSheet

    private lateinit var basketAdapter: BasketItemAdapter
    private var totalBasketItemPrice = 0.0
    private lateinit var basketData: List<BasketItemResponse>
    private lateinit var recyclerView: RecyclerView
    private lateinit var basketTotalPrice: TextView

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
        recyclerView = view.findViewById(R.id.basketList)
        basketTotalPrice = view.findViewById(R.id.basketTotalPrice)
        val placeOrderBtn: Button = view.findViewById(R.id.placeOrderBtn)

        loadBasketItem()

        placeOrderBtn.setOnClickListener {
            placeOrder()
        }

        paymentSheet = Builder { result ->
            when (result) {
                is PaymentSheetResult.Completed -> {
                    Log.d("Payment", "Payment successful")
                }

                is PaymentSheetResult.Canceled -> {
                    Log.d("Payment", "Payment cancelled")
                }

                is PaymentSheetResult.Failed -> {
                    Log.e("Payment", "Payment failed", result.error)
                }
            }
        }.build(this)

    }

    override fun onResume() {
        super.onResume()
        loadBasketItem()
    }

    fun loadBasketItem() {
        lifecycleScope.launch {
            try {
                val response = apiCall.getUserBasketItems()
                Log.d("SUCCEED", "dnsndjasdsa")

                if (response.isSuccessful) {

                    Log.d("SUCCEED", "dnsndjasdsa")
                    response.body()?.forEach { (totalPrice, items) ->
                        totalBasketItemPrice = totalPrice
                        basketData = items

                        recyclerView.adapter = BasketItemAdapter(basketData,
                            object : PetProductItemIdListener {
                                override fun onItemClickInfo(petProductId: Int?, toDelete: Boolean) {
                                    if (toDelete) {
                                        removeBasket(petProductId)
                                        return
                                    }
                                    val intent = Intent(requireActivity(), DetailPetProductActivity::class.java)
                                    intent.putExtra("petProductId", petProductId)
                                    startActivity(intent)
                                }
                            }, object : BasketItemListener {
                                override fun onBasketItemQuantitySave(basketItemId: Int, quantity: Int) {
                                    updateBasketQuantity(basketItemId, quantity)
                                    return
                                }

                            }
                        , lifecycleScope)
                        basketTotalPrice.text = "RM %.2f".format(totalBasketItemPrice)
                        Log.d("SUCCEED", "${basketData}")

                    }
                }

            } catch (e: HttpException) {

                Log.d("PET FAILED", "Something Happen... See ${e.response()}")
            } catch (e: Exception) {

                Log.d("PET FAILED", "Something Happen At", e)
            }
        }
    }

    fun updateBasketQuantity(id: Int?, quantity: Int) {
        lifecycleScope.launch {
            try {

                val response = apiCall.updateBasketItemQuantity(id, mapOf("quantity" to quantity))

                if (response.isSuccessful) {
                    loadBasketItem()
                }
            } catch (e: HttpException) {

            } catch (e: Exception) {

            }
        }
    }

    fun removeBasket(id: Int?) {
        lifecycleScope.launch {
            try {
                val response = apiCall.removeUserBasketItem(id)
                if (response.isSuccessful) {
                    loadBasketItem()
                }
            } catch (e: HttpException)  {

            } catch (e: Exception) {

            }
        }
    }

    fun placeOrder() {
        lifecycleScope.launch {
            try {
                val response = apiCall.checkUserProfile()

                if (response.isSuccessful) {
                    val response2 = apiCall.placeOrder()

                    if (response2.isSuccessful) {
                        val orderId = response2.body()


                        if (orderId == null || orderId == 0){
                            showAmountTooLargeDialog()
                            return@launch
                        }

                        loadPayment(orderId)
                    }
                } else {
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Please Finish Your Profile")
                        .setMessage(
                            "Please complete your profile before placing an order. " +
                                    "Make sure your name, phone number, address, and postal code are filled in."
                        )
                        .setPositiveButton("OK", null)
                        .show()
                }
            } catch (e: HttpException) {

            } catch (e: Exception) {

            } finally {
                parentFragmentManager.setFragmentResult(
                    "order_list_update",
                    bundleOf()
                )
            }
        }
    }


    fun loadPayment(orderId: Int) {
        lifecycleScope.launch {
            try {
                val response = apiCall.createPayment(orderId)
                if (response.isSuccessful) {
                    val clientSecret = response.body()?.clientSecret

                    if (clientSecret != null) {
                        paymentSheet.presentWithPaymentIntent(clientSecret)
                    }

                } else if (response.code() == 400) {
                    showAmountTooLargeDialog()
                }
            } catch (e: HttpException) {

            } catch (e: Exception) {

            }
        }
    }

    private fun showAmountTooLargeDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Amount Too Large")
            .setMessage("The payment amount is too large to process. Please check your order total and try again.")
            .setPositiveButton("OK", null)
            .show()
    }
}