package com.example.adurepets.fragments.fg_auth

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.models.PetShop
import com.example.adurepets.models.Seller
import com.example.adurepets.models.SellerRegisterRequest
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class SellerRegisterFragment :
    Fragment(R.layout.fragment_seller_register) {

    private lateinit var api: ApiService
    private var loading = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        api = RetrofitInstance.getApi(requireContext())

        val storeName = view.findViewById<TextInputEditText>(R.id.sellerRegisterStoreName)
        val storeNameLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterStoreNameLayout)
        val location = view.findViewById<TextInputEditText>(R.id.sellerRegisterLocation)
        val locationLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterLocationLayout)
        val shopDescription = view.findViewById<TextInputEditText>(R.id.sellerRegisterShopDescription)
        val shopDescriptionLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterShopDescriptionLayout)
        val sellerName = view.findViewById<TextInputEditText>(R.id.sellerRegisterName)
        val sellerNameLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterNameLayout)
        val email = view.findViewById<TextInputEditText>(R.id.sellerRegisterEmail)
        val emailLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterEmailLayout)
        val phone = view.findViewById<TextInputEditText>(R.id.sellerRegisterPhone)
        val phoneLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterPhoneLayout)
        val password = view.findViewById<TextInputEditText>(R.id.sellerRegisterPassword)
        val passwordLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterPasswordLayout)
        val confirmPassword = view.findViewById<TextInputEditText>(R.id.sellerRegisterConfirmPassword)
        val confirmPasswordLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterConfirmPasswordLayout)
        val registerButton = view.findViewById<Button>(R.id.sellerRegisterBtn)
        val loginButton = view.findViewById<TextView>(R.id.sellerRegisterLoginText)
        val loadingIcon = view.findViewById<ImageView>(R.id.sellerRegisterLoadingIcon)
        val authScreen = requireActivity().findViewById<FrameLayout>(R.id.authFrame)

        loginButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.authFrame, SellerLoginFragment())
                .addToBackStack(null)
                .commit()
        }

        registerButton.setOnClickListener {

            if (loading) return@setOnClickListener

            storeNameLayout.error = null
            locationLayout.error = null
            shopDescriptionLayout.error = null
            sellerNameLayout.error = null
            emailLayout.error = null
            phoneLayout.error = null
            passwordLayout.error = null
            confirmPasswordLayout.error = null

            val strStoreName = storeName.text.toString().trim()
            val strLocation = location.text.toString().trim()
            val strShopDesc = shopDescription.text.toString().trim()
            val strSellerName = sellerName.text.toString().trim()
            val strEmail = email.text.toString().trim()
            val strPhone = phone.text.toString().trim()
            val strPassword = password.text.toString().trim()
            val strConfirmPassword = confirmPassword.text.toString().trim()

            if (strStoreName.isEmpty()) {
                storeNameLayout.error = "Please enter your store name."
                return@setOnClickListener
            }

            if (strLocation.isEmpty()) {
                locationLayout.error = "Please enter your location."
                return@setOnClickListener
            }

            if (strShopDesc.isEmpty()) {
                shopDescriptionLayout.error = "Please enter a shop description."
                return@setOnClickListener
            }


            if (!strSellerName.matches(Regex("^[\\p{L} .'-]{2,50}$"))) {
                sellerNameLayout.error = "Enter your name (2 to 50 letters)."
                return@setOnClickListener
            }

            if (strEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(strEmail).matches()) {
                emailLayout.error = "Must be a valid email."
                return@setOnClickListener
            }

            if (!strPhone.matches(Regex("^\\+?[0-9 \\-]{7,20}$"))) {
                phoneLayout.error = "Enter a valid phone number."
                return@setOnClickListener
            }

            if (strPassword.isEmpty()) {
                passwordLayout.error = "Please enter your password."
                return@setOnClickListener
            }

            if (strConfirmPassword != strPassword) {
                confirmPasswordLayout.error = "Passwords don't match."
                return@setOnClickListener
            }

            val seller = Seller(
                email = strEmail,
                password = strPassword,
                name = strSellerName,
                phoneNumber = strPhone
            )
            val petShop = PetShop(
                name = strStoreName,
                location = strLocation,
                shopDescription = strShopDesc
            )

            lifecycleScope.launch {
                try {
                    loading = true
                    loadingIcon.visibility = View.VISIBLE
                    registerButton.text = ""

                    val response = api.sellerRegister(SellerRegisterRequest(seller, petShop))

                    if (response.isSuccessful) {
                        Snackbar.make(authScreen, "Seller Account Created Successfully!", Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(resources.getColor(R.color.primary))
                            .setTextColor(resources.getColor(R.color.white))
                            .show()

                        parentFragmentManager.beginTransaction()
                            .replace(R.id.authFrame, SellerLoginFragment())
                            .addToBackStack(null)
                            .commit()

                    } else if (response.code() == 400 || response.code() == 409) {
                        Snackbar.make(authScreen, "Seller Email Already Exists", Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(resources.getColor(R.color.error_red))
                            .setTextColor(resources.getColor(R.color.white))
                            .show()
                    } else {
                        Snackbar.make(authScreen, "Registration failed. Please try again.", Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(resources.getColor(R.color.error_red))
                            .setTextColor(resources.getColor(R.color.white))
                            .show()
                    }

                } catch (e: Exception) {
                    Log.e("SellerRegister", "Registration failed", e)
                    Snackbar.make(authScreen, "Network error during registration", Snackbar.LENGTH_SHORT)
                        .setBackgroundTint(resources.getColor(R.color.error_red))
                        .setTextColor(resources.getColor(R.color.white))
                        .show()
                } finally {
                    loading = false
                    loadingIcon.visibility = View.GONE
                    registerButton.text = "Register Store"
                }
            }
        }
    }
}
