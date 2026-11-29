package com.example.adurepets.fragments.fg_main

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.activities.DetailPetActivity
import com.example.adurepets.adapters.LikedPetsAdapter
import com.example.adurepets.adapters.PetRecommendAdapter
import com.example.adurepets.interfaces.PetItemIdListener
import kotlinx.coroutines.launch

class LikedPetsFragment : Fragment(R.layout.fragment_liked_pets) {
    private lateinit var apiCall: ApiService
    private lateinit var likedPetsRecycleView: RecyclerView
    private lateinit var recommendPetsRecycleView: RecyclerView

    private val petListener = object : PetItemIdListener {
        override fun onItemClickInfo(petId: Int?) {
            val intent = Intent(requireActivity(), DetailPetActivity::class.java)
            intent.putExtra("petId", petId)
            startActivity(intent)
        }

        override fun onItemClickUnLike(petId: Int?, unLike: Boolean) {
            if (unLike || petId == null) return
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val response = apiCall.unLikedPet(petId)
                    if (response.isSuccessful) loadLikedPets()
                } catch (e: Exception) {
                    Log.d("LikedPets", "Unlike failed", e)
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.isClickable = true
        apiCall = RetrofitInstance.getApi(requireContext())

        likedPetsRecycleView = view.findViewById(R.id.likedPetsList)
        recommendPetsRecycleView = view.findViewById(R.id.featuredPets)

        likedPetsRecycleView.layoutManager = StaggeredGridLayoutManager(
            2,
            StaggeredGridLayoutManager.VERTICAL
        ).apply {
            gapStrategy = StaggeredGridLayoutManager.GAP_HANDLING_MOVE_ITEMS_BETWEEN_SPANS
        }

        loadLikedPets()
        loadRecommendPets()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && isAdded && view != null) {
            loadLikedPets()
            loadRecommendPets()
        }
    }

    fun loadLikedPets() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = apiCall.getBasketItem()
                if (response.isSuccessful) {
                    val body = response.body()
                    val likedItems = body?.values?.flatten().orEmpty()
                    likedPetsRecycleView.adapter = LikedPetsAdapter(
                        likedItems,
                        petListener,
                        viewLifecycleOwner.lifecycleScope
                    )
                }
            } catch (e: Exception) {
                Log.d("LikedPets", "Load failed", e)
            }
        }
    }

    fun loadRecommendPets() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = apiCall.getUserRecommendation()
                if (response.isSuccessful) {
                    response.body()?.let {
                        recommendPetsRecycleView.adapter = PetRecommendAdapter(
                            it,
                            viewLifecycleOwner.lifecycleScope,
                            object : PetItemIdListener {
                                override fun onItemClickInfo(petId: Int?) {
                                    val intent = Intent(requireActivity(), DetailPetActivity::class.java)
                                    intent.putExtra("petId", petId)
                                    startActivity(intent)
                                }

                                override fun onItemClickUnLike(petId: Int?, unLike: Boolean) {}
                            }
                        )
                    }
                }
            } catch (e: Exception) {
                Log.d("LikedPets", "Recommend failed", e)
            }
        }
    }
}