package com.example.adurepets.fragments.fg_main

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentContainer
import androidx.fragment.app.FragmentContainerView
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.SessionManager
import com.example.adurepets.activities.AuthActivity
import com.example.adurepets.activities.IntroductionActivity
import com.example.adurepets.activities.ProfileActivity
import com.example.adurepets.activities.SellerDhbActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import retrofit2.HttpException

class SettingFragment: Fragment(R.layout.fragment_setting) {
    private lateinit var api: ApiService
    private lateinit var sessionManager: SessionManager
    private lateinit var settingMain: ConstraintLayout
    private lateinit var logOutText: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        api = RetrofitInstance.getApi(requireContext())
        sessionManager = SessionManager(requireContext())

        logOutText = view.findViewById(R.id.logOutBtn)
        settingMain = view.findViewById(R.id.settingMain)
        val profileBtn: Button = view.findViewById(R.id.profileBtn)

        logOutText.setOnClickListener {
            val intent = Intent(requireActivity(), IntroductionActivity::class.java)
            sessionManager.clearToken()
            startActivity(intent)
            requireActivity().finish()
        }
        profileBtn.setOnClickListener {
            val intent = Intent(requireContext(), ProfileActivity::class.java)
            startActivity(intent)
        }
    }
}