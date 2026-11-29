
package com.example.adurepets.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class EditDeliveryAddressFragment : Fragment() {

    private lateinit var apiCall: ApiService

    private lateinit var addressInput: TextInputEditText
    private lateinit var postalCodeInput: TextInputEditText

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_edit_address,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        apiCall = RetrofitInstance.getApi(requireContext())

        addressInput = view.findViewById(R.id.addressInput)
        postalCodeInput = view.findViewById(R.id.postalCodeInput)

        val saveBtn: MaterialButton = view.findViewById(R.id.saveAddressBtn)
        val cancelBtn: MaterialButton = view.findViewById(R.id.cancelAddressBtn)

        loadAddress()
        cancelBtn.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        saveBtn.setOnClickListener {
            saveAddress()
        }
    }

    private fun loadAddress() {

        viewLifecycleOwner.lifecycleScope.launch {

            try {

                val response = apiCall.getUserProfile()

                if (response.isSuccessful) {

                    val profile = response.body()

                    if (profile != null) {
                        addressInput.setText(profile.address ?: "")
                        postalCodeInput.setText(profile.postalCode ?: "")
                    }

                } else {
                    showMessage("Failed to load delivery address")
                }

            } catch (e: Exception) {
                showMessage("Unable to load delivery address")
            }
        }
    }

    private fun saveAddress() {

        val address = addressInput.text.toString().trim()
        val postalCode = postalCodeInput.text.toString().trim()

        if (address.isBlank()) {
            addressInput.error = "Enter your delivery address"
            return
        }

        if (postalCode.isBlank()) {
            postalCodeInput.error = "Enter your postal code"
            return
        }

        val updateColumn = hashMapOf(
            "address" to address,
            "postalCode" to postalCode
        )

        viewLifecycleOwner.lifecycleScope.launch {

            try {

                val response = apiCall.updateUserInfo(updateColumn)

                if (response.isSuccessful) {

                    showMessage("Delivery address updated successfully")

                    parentFragmentManager.popBackStack()

                } else {
                    showMessage("Failed to update delivery address")
                }

            } catch (e: Exception) {
                showMessage("Something went wrong")
            }
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}
