package com.example.adurepets.fragments.fg_profile

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class EditShopInfoFragment : Fragment(R.layout.fragment_edit_shop_info) {

    private lateinit var apiCall: ApiService

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.isClickable = true
        apiCall = RetrofitInstance.getApi(requireContext())

        val nameLayout = view.findViewById<TextInputLayout>(R.id.shopNameLayout)
        val nameInput = view.findViewById<TextInputEditText>(R.id.shopNameInput)
        val locationInput = view.findViewById<TextInputEditText>(R.id.shopLocationInput)
        val descriptionInput = view.findViewById<TextInputEditText>(R.id.shopDescriptionInput)
        val saveBtn = view.findViewById<MaterialButton>(R.id.saveShopBtn)
        val cancelBtn = view.findViewById<MaterialButton>(R.id.cancelShopBtn)

        view.findViewById<ImageButton>(R.id.shopBackButton).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        cancelBtn.setOnClickListener { parentFragmentManager.popBackStack() }

        loadShop(nameInput, locationInput, descriptionInput)

        saveBtn.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val location = locationInput.text.toString().trim()
            val description = descriptionInput.text.toString().trim()

            nameLayout.error = null
            if (name.isEmpty()) {
                nameLayout.error = "Shop name is required"
                return@setOnClickListener
            }

            val changes = hashMapOf(
                "name" to name,
                "location" to location,
                "shopDescription" to description
            )

            saveBtn.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val response = apiCall.updateSellerShop(changes)
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), "Shop info updated", Toast.LENGTH_SHORT).show()
                        parentFragmentManager.popBackStack()
                    } else {
                        val body = response.errorBody()?.string().orEmpty()
                        Log.d("EditShopInfo", "Failed ${response.code()}: $body")
                        val msg = if (response.code() >= 500) "Server error. Please try again."
                        else body.ifBlank { "Update failed" }
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Log.d("EditShopInfo", "Update error", e)
                    Toast.makeText(requireContext(), "Network error. Check your connection.", Toast.LENGTH_LONG).show()
                } finally {
                    saveBtn.isEnabled = true
                }
            }
        }
    }

    private fun loadShop(
        nameInput: TextInputEditText,
        locationInput: TextInputEditText,
        descriptionInput: TextInputEditText
    ) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = apiCall.getSellerShop()
                if (response.isSuccessful) {
                    response.body()?.let {
                        nameInput.setText(it.name.orEmpty())
                        locationInput.setText(it.location.orEmpty())
                        descriptionInput.setText(it.shopDescription.orEmpty())
                    }
                }
            } catch (e: Exception) {
                Log.d("EditShopInfo", "Load shop failed", e)
            }
        }
    }
}