
package com.example.adurepets.activities

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.view.MotionEvent
import android.view.animation.AnimationUtils
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.graphics.toColorInt
import androidx.fragment.app.Fragment
import com.example.adurepets.R
import com.example.adurepets.SessionManager
import com.example.adurepets.fragments.fg_main.HomeFragment
import com.example.adurepets.fragments.fg_main.OrdersFragment
import com.example.adurepets.fragments.fg_main.ShoppingFragment
import com.example.adurepets.fragments.fg_main.BasketFragment
import com.example.adurepets.fragments.fg_main.LikedPetsFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class MainActivity : AppCompatActivity() {

    private val homeFragment = HomeFragment()
    private val shoppingFragment = ShoppingFragment()
    private val likedPetsFragment = LikedPetsFragment()

    private lateinit var sessionManager: SessionManager
    private lateinit var fromThatBtn: MaterialButton

    private var currentNavBtnId: Int = R.id.homeBtn
    private var currentFragment: Fragment = homeFragment

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val focusedView = currentFocus
            if (focusedView is TextInputEditText) {
                val rect = Rect()
                focusedView.getGlobalVisibleRect(rect)
                if (!rect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                    focusedView.clearFocus()
                    val windowKeyBoard = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                    windowKeyBoard.hideSoftInputFromWindow(
                        focusedView.windowToken, 0
                    )
                }
            }
        }
        return super.dispatchTouchEvent(event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        window.statusBarColor = "#8B5E3C".toColorInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            WindowInsetsCompat.CONSUMED
        }

        sessionManager = SessionManager(this)

        if (sessionManager.getToken() == null || !sessionManager.isUser()) {
            val intent = Intent(this, IntroductionActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        setupFragments()

        val navigationButtons = listOf(
            findViewById<MaterialButton>(R.id.shopBtn),
            findViewById<MaterialButton>(R.id.homeBtn),
            findViewById<MaterialButton>(R.id.iBtnLove)
        )

        fromThatBtn = findViewById(R.id.homeBtn)
        fromThatBtn.isChecked = true

        fromThatBtn.startAnimation(
            AnimationUtils.loadAnimation(this, R.anim.scale_in)
        )

        navigationButtons.forEach { view ->

            view.setOnClickListener {

                if (view.id != currentNavBtnId) {

                    fromThatBtn.startAnimation(
                        AnimationUtils.loadAnimation(this, R.anim.scale_out)
                    )

                    view.startAnimation(
                        AnimationUtils.loadAnimation(this, R.anim.scale_in)
                    )

                    navigation(view.id)

                    fromThatBtn = view
                }
            }
        }

        findViewById<MaterialButton>(R.id.iBtnUser).setOnClickListener {

            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
    }

    fun navigation(btnId: Int) {

        if (btnId == currentNavBtnId) return

        val targetFragment = when (btnId) {
            R.id.shopBtn -> shoppingFragment
            R.id.homeBtn -> homeFragment
            R.id.iBtnLove -> likedPetsFragment
            else -> return
        }

        supportFragmentManager.beginTransaction()
            .hide(currentFragment)
            .show(targetFragment)
            .commit()

        currentNavBtnId = btnId
        currentFragment = targetFragment

        // Update selected navigation button
        listOf(
            R.id.shopBtn,
            R.id.homeBtn,
            R.id.iBtnLove
        ).forEach { id ->
            findViewById<MaterialButton>(id).isChecked = (id == btnId)
        }
    }

    private fun setupFragments() {
        supportFragmentManager.beginTransaction()
            .add(R.id.mainView, shoppingFragment)
            .hide(shoppingFragment)
            .add(R.id.mainView, likedPetsFragment)
            .hide(likedPetsFragment)
            .add(R.id.mainView, homeFragment)
            .commit()
    }
}
