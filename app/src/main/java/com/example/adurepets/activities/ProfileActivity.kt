
package com.example.adurepets.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentContainerView
import androidx.fragment.app.commit
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.SessionManager
import com.example.adurepets.fragments.EditDeliveryAddressFragment
import com.example.adurepets.fragments.EditProfileFragment
import com.example.adurepets.fragments.fg_main.ConversationFragment
import com.example.adurepets.fragments.fg_main.OrdersFragment
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var apiCall: ApiService
    private lateinit var sessionManager: SessionManager

    private lateinit var profileName: TextView
    private lateinit var profileEmail: TextView
    private lateinit var avatarInitial: TextView

    private lateinit var profileScroll : NestedScrollView
    private lateinit var fragmentContainer : FragmentContainerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)
        window.statusBarColor = "#8B5E3C".toColorInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            WindowInsetsCompat.CONSUMED
        }

        apiCall = RetrofitInstance.getApi(this)
        sessionManager = SessionManager(this)

        profileName = findViewById(R.id.profileName)
        profileEmail = findViewById(R.id.profileEmail)
        avatarInitial = findViewById(R.id.avatarInitial)
        profileScroll = findViewById(R.id.profileScroll)
        fragmentContainer = findViewById(R.id.profileFragmentContainer)
        val editProfileBtn: MaterialButton = findViewById(R.id.editProfileBtn)
        val deliveryAddressesBtn: LinearLayout = findViewById(R.id.deliveryAddressesBtn)


        val logOutBtn: MaterialButton = findViewById(R.id.logOutBtn)

        loadProfile()

        findViewById<ImageButton>(R.id.backButton).setOnClickListener {
            finish()
        }

        editProfileBtn.setOnClickListener {
            openFragment(EditProfileFragment())
        }

        deliveryAddressesBtn.setOnClickListener {
            openFragment(EditDeliveryAddressFragment())
        }
        findViewById<LinearLayout>(R.id.orders).setOnClickListener {
            openFragment(OrdersFragment())
        }
        findViewById<LinearLayout>(R.id.messages).setOnClickListener {
            openFragment(ConversationFragment())
        }
        logOutBtn.setOnClickListener {

            sessionManager.clearToken()

            val intent = Intent(this, IntroductionActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            startActivity(intent)
        }

        supportFragmentManager.addOnBackStackChangedListener {

            val isFragmentOpen =
                supportFragmentManager.backStackEntryCount > 0

            profileScroll.visibility =
                if (isFragmentOpen) View.GONE else View.VISIBLE

            fragmentContainer.visibility =
                if (isFragmentOpen) View.VISIBLE else View.GONE
        }
    }

    private fun loadProfile() {

        lifecycleScope.launch {

            try {
                val response = apiCall.getUserProfile()

                if (response.isSuccessful) {

                    val profile = response.body()

                    if (profile != null) {

                        profileName.text = profile.name
                        profileEmail.text = profile.email

                        avatarInitial.text = profile.name
                            ?.trim()
                            ?.firstOrNull()
                            ?.uppercase() ?: "?"
                    }
                } else {
                    Log.e("PROFILE", "Failed to load profile: ${response.message()}")
                }
            } catch (e: Exception) {
                Log.e("PROFILE", "Error loading profile", e)
            }
        }
    }
    fun openFragment(fragment: Fragment) {

        profileScroll.visibility = View.GONE
        fragmentContainer.visibility = View.VISIBLE

        supportFragmentManager.commit {
            replace(R.id.profileFragmentContainer, fragment)
            addToBackStack(null)
        }
    }
}
