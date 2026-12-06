package com.example.adurepets.fragments.fg_dashboard

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.SessionManager
import com.example.adurepets.activities.IntroductionActivity
import com.example.adurepets.fragments.fg_profile.EditSellerProfileFragment
import com.example.adurepets.fragments.fg_profile.EditShopInfoFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class SellerSettingFragment : Fragment(R.layout.fragment_seller_setting) {

    private lateinit var sessionManager: SessionManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.isClickable = true

        sessionManager = SessionManager(requireContext())
        loadSellerProfile(view)
        view.findViewById<MaterialButton>(R.id.sellerLogoutBtn).setOnClickListener {
            showLogoutConfirmation()
        }

        view.findViewById<ImageButton>(R.id.sellerBackButton).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        view.findViewById<MaterialButton>(R.id.sellerEditProfileBtn).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, EditSellerProfileFragment(), "EditSellerProfile")
                .addToBackStack("EditSellerProfile")
                .commit()
        }

        view.findViewById<LinearLayout>(R.id.rowSellerAccount).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, EditShopInfoFragment(), "EditShopInfo")
                .addToBackStack("EditShopInfo")
                .commit()
        }
        view.findViewById<LinearLayout>(R.id.rowSellerMessages).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, SellerConversation(), "SellerConversation")
                .addToBackStack("SellerConversation")
                .commit()
        }
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Log Out")
            .setMessage("Are you sure you want to log out?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Log Out") { _, _ ->
                sessionManager.clearToken()
                val intent = Intent(requireActivity(), IntroductionActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }
            .show()
    }

    private fun loadSellerProfile(view: View) {
        val nameText = view.findViewById<TextView>(R.id.sellerName)
        val emailText = view.findViewById<TextView>(R.id.sellerEmail)
        val avatarText = view.findViewById<TextView>(R.id.sellerAvatarInitial)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val apiCall = RetrofitInstance.getApi(requireContext())
                val response = apiCall.getSellerProfile()

                if (response.isSuccessful) {
                    val seller = response.body()
                    nameText.text = seller?.name.orEmpty()
                    emailText.text = seller?.email.orEmpty()

                    avatarText.text = seller?.name
                        ?.firstOrNull()
                        ?.uppercaseChar()
                        ?.toString() ?: "S"
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}