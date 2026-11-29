package com.example.adurepets.fragments.fg_auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.util.Log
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
import com.example.adurepets.SessionManager
import com.example.adurepets.activities.MainActivity
import com.example.adurepets.activities.SellerDhbActivity
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class SellerLoginFragment: Fragment(R.layout.fragment_seller_login) {

    private lateinit var api: ApiService
    private lateinit var sessionManager: SessionManager

    private var loading = false

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        api = RetrofitInstance.getApi(requireContext())
        sessionManager = SessionManager(requireContext())

        val email = view.findViewById<TextInputEditText>(R.id.sellerLoginEmail)
        val emailLayout = view.findViewById<TextInputLayout>(R.id.sellerLoginEmailLayout)
        val password = view.findViewById<TextInputEditText>(R.id.sellerLoginPassword)
        val passwordLayout = view.findViewById<TextInputLayout>(R.id.sellerLoginPasswordLayout)
        val loginButton = view.findViewById<Button>(R.id.sellerLoginBtn)
        val registerButton = view.findViewById<TextView>(R.id.sellerLoginRegisterText)
        val loadingIcon = view.findViewById<ImageView>(R.id.sellerLoginLoadingIcon)

        val authScreen = requireActivity().findViewById<FrameLayout>(R.id.authFrame)

        registerButton.setOnClickListener {

            parentFragmentManager.beginTransaction()
                .replace(R.id.authFrame, SellerRegisterFragment())
                .addToBackStack(null)
                .commit()
        }

        loginButton.setOnClickListener {

            if (loading) return@setOnClickListener

            emailLayout.error = null
            passwordLayout.error = null

            val strEmail = email.text.toString().trim()

            val strPassword = password.text.toString().trim()

            if (strEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(strEmail).matches()) {
                emailLayout.error = "Must be a valid email."
                return@setOnClickListener
            }

            if (strPassword.isEmpty()) {
                passwordLayout.error = "Please enter your password."
                return@setOnClickListener
            }

            val credentials = mapOf("email" to strEmail, "password" to strPassword)

            lifecycleScope.launch {
                try {
                    loading = true
                    loadingIcon.visibility = View.VISIBLE
                    loginButton.text = ""
                    val response = api.sellerLogin(credentials)

                    if (response.isSuccessful) {
                        val token = response.body()
                        if (token != null) {
                            sessionManager.saveSellerToken(response.body()!!.string())
                            val intent = Intent(requireActivity(), SellerDhbActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                            startActivity(intent)
                            requireActivity().finish()
                        }

                    } else if (response.code() == 401) {

                        Snackbar.make(authScreen, "Invalid Seller Email Or Password", Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(
                                resources.getColor(
                                    R.color.error_red
                                )
                            )
                            .setTextColor(
                                resources.getColor(
                                    R.color.white
                                )
                            )
                            .show()
                    }
                } catch (e: Exception) {
                    Log.e("SellerLogin", "Login failed", e)
                } finally {

                    loading = false
                    loadingIcon.visibility = View.GONE
                    loginButton.text = "Login"
                }
            }
        }
    }
}