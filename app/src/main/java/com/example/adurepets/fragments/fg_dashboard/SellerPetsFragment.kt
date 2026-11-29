package com.example.adurepets.fragments.fg_dashboard

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.toColorInt
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.activities.NewPetActivity
import com.example.adurepets.activities.UpdatePetActivity
import com.example.adurepets.adapters.SellerPetListAdapter
import com.example.adurepets.interfaces.PetItemIdListener
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch
import retrofit2.HttpException


class SellerPetsFragment: DialogFragment(R.layout.fragment_seller_pets_dhb) {
    private lateinit var api: ApiService
    private lateinit var recyclerView: RecyclerView
    private lateinit var petCountText: TextView
    private lateinit var availablePetCount: TextView
    private lateinit var petAdapter: SellerPetListAdapter
    private val LOWTHRESHOLD = 2
    private val MEDIUMTHRESHOLD = 3

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        api = RetrofitInstance.getApi(requireContext())
        val newPetBtn: FloatingActionButton = view.findViewById(R.id.newPetBtn)
        recyclerView = view.findViewById(R.id.petTableRecyclerView)
        petCountText = view.findViewById(R.id.petCountText)
        availablePetCount = view.findViewById(R.id.availablePetCount)

        petAdapter = SellerPetListAdapter(object : PetItemIdListener {
            override fun onItemClickInfo(petId: Int?) {
                val intent = Intent(requireContext(), UpdatePetActivity::class.java)
                intent.putExtra("petId", petId)
                startActivity(intent)
            }
            override fun onItemClickUnLike(petId: Int?, unLike: Boolean) {}
        })
        recyclerView.adapter = petAdapter

        newPetBtn.setOnClickListener {
            startActivity(Intent(requireActivity(), NewPetActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (view != null) update()
    }

    fun update() {
        lifecycleScope.launch {
            try {
                val response = api.getSellersPets()
                if (response.isSuccessful) {
                    val pets = response.body().orEmpty()
                    bindCounts(pets.size, pets.count { it.available })
                    petAdapter.submit(pets)
                }
            } catch (e: HttpException) {
                Log.d("SellerPets", "HTTP error", e)
            } catch (e: Exception) {
                Log.d("SellerPets", "Load error", e)
            }
        }
    }
    private fun bindCounts(total: Int, available: Int) {
        petCountText.text = if (total == 1) "1 Pet listed" else "$total Pets listed"
        availablePetCount.text = "$available Available"

        val (bg, fg) = when {
            available <= LOWTHRESHOLD    -> "#FBE0DD" to "#B3372F"
            available <= MEDIUMTHRESHOLD -> "#FBE3A1" to "#7A4F1F"
            else                          -> "#CDEBC5" to "#25602B"
        }
        availablePetCount.backgroundTintList = ColorStateList.valueOf(bg.toColorInt())
        availablePetCount.setTextColor(fg.toColorInt())
    }
}