package com.example.adurepets.fragments.fg_auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.models.User
import com.github.penfeizhou.animation.apng.APNGDrawable
import com.github.penfeizhou.animation.loader.ResourceStreamLoader
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import retrofit2.HttpException

class RegisterFragment: Fragment(R.layout.fragment_register) {

    private lateinit var api: ApiService
    private var loading = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val registerSignInBtn: TextView = view.findViewById(R.id.registerSignInText)
        val registerUsername: TextInputEditText = view.findViewById(R.id.registerUsername)
        val registerUsernameLayout: TextInputLayout = view.findViewById(R.id.registerUsernameLayout)
        val registerEmail: TextInputEditText = view.findViewById(R.id.registerEmail)
        val registerEmailLayout: TextInputLayout = view.findViewById(R.id.registerEmailLayout)
        val registerPassword: TextInputEditText = view.findViewById(R.id.registerPassword)
        val registerPasswordLayout: TextInputLayout = view.findViewById(R.id.registerPasswordLayout)
        val registerConfirmPassword: TextInputEditText = view.findViewById(R.id.registerConfirmPassword)
        val registerConfirmPasswordLayout: TextInputLayout = view.findViewById(R.id.registerConfirmPasswordLayout)

        api = RetrofitInstance.getApi(requireContext())

        val registerBtn: Button = view.findViewById(R.id.registerBtn)
        val registerProgressBar: ProgressBar = view.findViewById(R.id.registerBar)

        val authScreen: FrameLayout = requireActivity().findViewById(R.id.authFrame)

        registerSignInBtn.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_right)
                .replace(R.id.authFrame, LoginFragment())
                .addToBackStack(null)
                .commit()
        }

        registerBtn.setOnClickListener {
            if (loading) return@setOnClickListener
            registerUsernameLayout.error = null
            registerEmailLayout.error = null
            registerPasswordLayout.error = null
            registerConfirmPasswordLayout.error = null

            val strUsername = registerUsername.text.toString().trim()
            val strEmail = registerEmail.text.toString().trim()
            val strPassword = registerPassword.text.toString().trim()
            val strConfirmPassword = registerConfirmPassword.text.toString().trim()

            if (strUsername == ""){
                registerUsernameLayout.error = "Please Enter Your Username"
                return@setOnClickListener
            }
            if (strEmail == "" || !Patterns.EMAIL_ADDRESS.matcher(strEmail).matches()){
                registerEmailLayout.error = "Must Be A Valid Email."
                return@setOnClickListener
            }
            if (strPassword == ""){
                registerPasswordLayout.error = "Please Enter Your Password"
                return@setOnClickListener
            }
            if (strConfirmPassword != strPassword){
                registerConfirmPasswordLayout.error = "Confirm Password Don't Match"
                return@setOnClickListener
            }


            val newUser = User(strUsername, strEmail, strPassword)

            lifecycleScope.launch {
                try {
                    loading = true
                    registerProgressBar.visibility = View.VISIBLE
                    registerBtn.text = ""

                    val onRegistration = api.register(newUser)
                    if (onRegistration.isSuccessful) {
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.authFrame, LoginFragment())
                            .addToBackStack(null)
                            .commit()
                    }
                    if (onRegistration.code() == 400) {
                        Snackbar.make(authScreen, "User Already Exist", Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(resources.getColor(R.color.error_red))
                            .setTextColor(resources.getColor(R.color.white))
                            .show()
                    }
                    loading = false
                    registerBtn.text = "Register"
                    registerProgressBar.visibility = View.GONE


                } catch (e: HttpException) {
                    val errorResponse = e.response()?.errorBody()?.string()
                    Log.e("Registration", "Server rejected request: Code ${e.code()} - $errorResponse")
                } catch (e: Exception) {
                    Log.e("Registration", "Network/Unexpected error happened!", e)
                }
            }

        }

    }
}