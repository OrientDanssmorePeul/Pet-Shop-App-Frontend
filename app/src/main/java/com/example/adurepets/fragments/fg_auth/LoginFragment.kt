package com.example.adurepets.fragments.fg_auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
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
import com.example.adurepets.SessionManager
import com.example.adurepets.activities.MainActivity
import com.github.penfeizhou.animation.apng.APNGDrawable
import com.github.penfeizhou.animation.loader.ResourceStreamLoader
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginFragment: Fragment(R.layout.fragment_login) {

    private lateinit var api: ApiService
    private lateinit var sessionManager: SessionManager
    private var loading = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        api = RetrofitInstance.getApi(requireContext())
        sessionManager = SessionManager(requireContext())
        val loginSignUpBtn : TextView = view.findViewById(R.id.loginSignUpText)
        val loginEmail: TextInputEditText = view.findViewById(R.id.loginEmail)
        val loginEmailLayout: TextInputLayout = view.findViewById(R.id.loginEmailLayout)
        val loginPassword: TextInputEditText = view.findViewById(R.id.loginPassword)
        val loginPasswordLayout: TextInputLayout = view.findViewById(R.id.loginPasswordLayout)
        val loginBtn: Button = view.findViewById(R.id.loginBtn)
        val loginProgressBar: ProgressBar = view.findViewById(R.id.loadingBar)
        val authScreen: FrameLayout = requireActivity().findViewById(R.id.authFrame)

        loginSignUpBtn.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_left)
                .replace(R.id.authFrame, RegisterFragment())
                .addToBackStack(null)
                .commit()

        }

        loginBtn.setOnClickListener {
            if (loading) return@setOnClickListener
            loginEmailLayout.error = null
            loginPasswordLayout.error = null

            val strEmail = loginEmail.text.toString().trim()
            val strPassword = loginPassword.text.toString().trim()

            if (strEmail == "" || strPassword == "") return@setOnClickListener

            val userDetail = mutableMapOf<String, String>()
            userDetail["email"] = strEmail
            userDetail["password"] = strPassword

            lifecycleScope.launch {
                try {
                    loading = true
                    loginBtn.text = ""
                    loginProgressBar.visibility = View.VISIBLE
                    val onLogin = api.login(userDetail)
                    if (onLogin.isSuccessful) {
                        sessionManager.saveUserToken(onLogin.body()!!.string())
                        val intent = Intent(requireActivity(), MainActivity::class.java)
                        startActivity(intent)
                        requireActivity().finish()
                    }
                    if (onLogin.code() == 401) {
                        Snackbar.make(authScreen, "Invalid Email Or Password", Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(resources.getColor(R.color.error_red))
                            .setTextColor(resources.getColor(R.color.white))
                            .show()
                    }
                    loading = false
                    loginBtn.text = "Login"
                    loginProgressBar.visibility = View.GONE
                } catch (e: HttpException) {

                    Log.d("Login", "fsdfds")
                    val errorResponse = e.response()?.errorBody()?.string()
                    Log.e("Login", "Server rejected request: Code ${e.code()} - $errorResponse")
                } catch (e: Exception) {

                    Log.e("Login", "Network/Unexpected error happened!", e)

                }
            }

        }

    }
}