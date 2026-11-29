package com.example.adurepets.fragments.fg_profile

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import retrofit2.HttpException

class EditSellerProfileFragment : Fragment(R.layout.fragment_edit_seller_profile) {
    private lateinit var apiCall: ApiService

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        apiCall = RetrofitInstance.getApi(requireContext())

        val nameLayout = view.findViewById<TextInputLayout>(R.id.sellerNameLayout)
        val nameInput = view.findViewById<TextInputEditText>(R.id.sellerNameInput)
        val emailLayout = view.findViewById<TextInputLayout>(R.id.sellerEmailLayout)
        val emailInput = view.findViewById<TextInputEditText>(R.id.sellerEmailInput)
        val phoneLayout = view.findViewById<TextInputLayout>(R.id.sellerPhoneLayout)
        val phoneInput = view.findViewById<TextInputEditText>(R.id.sellerPhoneInput)
        val passwordLayout = view.findViewById<TextInputLayout>(R.id.sellerPasswordLayout)
        val passwordInput = view.findViewById<TextInputEditText>(R.id.sellerPasswordInput)
        val confirmLayout = view.findViewById<TextInputLayout>(R.id.sellerConfirmPasswordLayout)
        val confirmInput = view.findViewById<TextInputEditText>(R.id.sellerConfirmPasswordInput)
        val saveBtn = view.findViewById<MaterialButton>(R.id.saveSellerProfileBtn)
        val cancelBtn = view.findViewById<MaterialButton>(R.id.cancelSellerProfileBtn)

        loadProfile(nameInput, emailInput, phoneInput)

        cancelBtn.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        saveBtn.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()
            val confirm = confirmInput.text.toString()
            val phone = phoneInput.text.toString().trim()
            val name = nameInput.text.toString().trim()
            nameLayout.error = null

            phoneLayout.error = null
            emailLayout.error = null
            passwordLayout.error = null
            confirmLayout.error = null

            if (!name.matches(Regex("^[\\p{L} .'-]{2,50}$"))) {
                nameLayout.error = "Enter your name (2 to 50 letters)"
                return@setOnClickListener
            }

            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailLayout.error = "Enter a valid email"
                return@setOnClickListener
            }
            if (!phone.matches(Regex("^\\+?[0-9 \\-]{7,20}$"))) {
                phoneLayout.error = "Enter a valid phone number"
                return@setOnClickListener
            }

            if (password.isNotEmpty() && password.length < 8) {
                passwordLayout.error = "At least 8 characters"
                return@setOnClickListener
            }
            if (password != confirm) {
                confirmLayout.error = "Passwords don't match"
                return@setOnClickListener
            }

            val changes = hashMapOf("name" to name, "email" to email, "phoneNumber" to phone)
            if (password.isNotEmpty()) changes["password"] = password

            saveBtn.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val response = apiCall.updateSellerInfo(changes)
                    if (response.isSuccessful) {
                        parentFragmentManager.popBackStack()
                    } else {
                        emailLayout.error = response.errorBody()?.string() ?: "Update failed. The email may already be in use."
                    }
                } catch (e: HttpException) {

                } catch (e: Exception) {

                } finally {
                    saveBtn.isEnabled = true
                }
            }
        }
    }

    private fun loadProfile(
        nameInput: TextInputEditText,
        emailInput: TextInputEditText,
        phoneInput: TextInputEditText
    ) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = apiCall.getSellerProfile()
                if (response.isSuccessful) {
                    nameInput.setText(response.body()?.name.orEmpty())
                    emailInput.setText(response.body()?.email.orEmpty())
                    phoneInput.setText(response.body()?.phoneNumber.orEmpty())
                }
            } catch (e: Exception) {
                Log.d("EditSellerProfile", "Load failed", e)
            }
        }
    }
}