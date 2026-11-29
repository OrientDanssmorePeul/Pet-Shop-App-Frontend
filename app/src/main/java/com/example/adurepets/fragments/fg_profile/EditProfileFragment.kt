package com.example.adurepets.fragments

import android.os.Bundle
import android.util.Patterns
import android.view.View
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

class EditProfileFragment : Fragment(R.layout.fragment_edit_profile) {

    private lateinit var apiCall: ApiService

    private lateinit var nameLayout: TextInputLayout
    private lateinit var emailLayout: TextInputLayout
    private lateinit var currentPasswordLayout: TextInputLayout
    private lateinit var newPasswordLayout: TextInputLayout
    private lateinit var confirmPasswordLayout: TextInputLayout

    private lateinit var nameInput: TextInputEditText
    private lateinit var emailInput: TextInputEditText
    private lateinit var phoneInput: TextInputEditText
    private lateinit var currentPasswordInput: TextInputEditText
    private lateinit var newPasswordInput: TextInputEditText
    private lateinit var confirmPasswordInput: TextInputEditText

    private lateinit var saveBtn: MaterialButton

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.isClickable = true   // stop touches reaching the screen behind
        apiCall = RetrofitInstance.getApi(requireContext())

        nameLayout = view.findViewById(R.id.nameLayout)
        emailLayout = view.findViewById(R.id.emailLayout)
        currentPasswordLayout = view.findViewById(R.id.currentPasswordLayout)
        newPasswordLayout = view.findViewById(R.id.newPasswordLayout)
        confirmPasswordLayout = view.findViewById(R.id.confirmPasswordLayout)

        nameInput = view.findViewById(R.id.nameInput)
        emailInput = view.findViewById(R.id.emailInput)
        phoneInput = view.findViewById(R.id.phoneInput)
        currentPasswordInput = view.findViewById(R.id.currentPasswordInput)
        newPasswordInput = view.findViewById(R.id.newPasswordInput)
        confirmPasswordInput = view.findViewById(R.id.confirmPasswordInput)

        saveBtn = view.findViewById(R.id.saveProfileBtn)

        view.findViewById<MaterialButton>(R.id.cancelProfileBtn).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        saveBtn.setOnClickListener { saveProfile() }

        loadProfile()
    }

    private fun loadProfile() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = apiCall.getUserProfile()
                if (response.isSuccessful) {
                    response.body()?.let { profile ->
                        nameInput.setText(profile.name.orEmpty())
                        emailInput.setText(profile.email.orEmpty())
                        phoneInput.setText(profile.phoneNumber.orEmpty())
                    }
                } else {
                    showMessage("Failed to load profile")
                }
            } catch (e: Exception) {
                showMessage("Unable to load profile")
            }
        }
    }

    private fun saveProfile() {
        val name = nameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()

        val current = currentPasswordInput.text.toString()
        val newPass = newPasswordInput.text.toString()
        val confirm = confirmPasswordInput.text.toString()

        clearErrors()

        if (name.isBlank()) {
            nameLayout.error = "Enter your username"
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.error = "Enter a valid email"
            return
        }

        val changes = hashMapOf(
            "name" to name,
            "email" to email,
            "phoneNumber" to phone
        )

        val wantsPasswordChange = current.isNotEmpty() || newPass.isNotEmpty() || confirm.isNotEmpty()
        if (wantsPasswordChange) {
            if (current.isEmpty()) {
                currentPasswordLayout.error = "Enter your current password"
                return
            }
            if (newPass.length < 8 || newPass.toByteArray(Charsets.UTF_8).size > 72) {
                newPasswordLayout.error = "Use 8 to 72 characters"
                return
            }
            if (newPass != confirm) {
                confirmPasswordLayout.error = "Passwords don't match"
                return
            }
            if (newPass == current) {
                newPasswordLayout.error = "Must be different from your current password"
                return
            }
            changes["oldPassword"] = current
            changes["password"] = newPass
        }

        saveBtn.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = apiCall.updateUserInfo(changes)
                if (response.isSuccessful) {
                    showMessage("Profile updated")
                    parentFragmentManager.popBackStack()
                } else if (response.code() >= 500) {
                    showMessage("Server error. Please try again.")
                } else if (wantsPasswordChange) {
                    currentPasswordLayout.error = "Current password is incorrect"
                } else {
                    showMessage("Failed to update profile. The email may already be in use.")
                }
            } catch (e: Exception) {
                showMessage("Something went wrong")
            } finally {
                saveBtn.isEnabled = true
            }
        }
    }

    private fun clearErrors() {
        nameLayout.error = null
        emailLayout.error = null
        currentPasswordLayout.error = null
        newPasswordLayout.error = null
        confirmPasswordLayout.error = null
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}