package com.example.adurepets.fragments.fg_main

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.motion.widget.MotionLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.activities.DetailPetActivity
import com.example.adurepets.adapters.PetListAdapter
import com.example.adurepets.adapters.PetRecommendAdapter
import com.example.adurepets.databinding.FragmentHomeBinding
import com.example.adurepets.fragments.backdrop.BackdropFilterFragmentShp
import com.example.adurepets.interfaces.PetItemIdListener
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch
import retrofit2.HttpException

class HomeFragment: Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private lateinit var apiCall: ApiService
    private lateinit var petRecommendAdapter: PetRecommendAdapter
    private lateinit var petListAdapter: PetListAdapter
    private var isLoading = false
    private val perPageLimit = 10
    private var pageCount = 0
    private var pages = 1
    private var currentListType: String? = null
    private var currentAnimalTypes: MutableList<String>? = null
    private var currentMinPrice: Double? = null
    private var currentMaxPrice: Double? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        apiCall = RetrofitInstance.getApi(requireContext())
        val navigationContainer: ConstraintLayout = requireActivity().findViewById(R.id.navigationContainer)

        petListAdapter = PetListAdapter(emptyList(), object : PetItemIdListener {
            override fun onItemClickInfo(petId: Int?) {
                val intent = Intent(requireActivity(), DetailPetActivity::class.java)
                intent.putExtra("petId", petId)
                startActivity(intent)
            }

            override fun onItemClickUnLike(petId: Int?, unLike: Boolean) {}
        }, lifecycleScope)
        binding.mainRecyclerView.adapter = petListAdapter

        loadUsersName()
        loadRecommendPets()
        loadPets(
            pages,
            null,
            currentListType,
            currentAnimalTypes,
            currentMinPrice,
            currentMaxPrice
        )

        binding.categoriesWrapper.setOnCheckedStateChangeListener { group, checkedIds ->
            if (binding.homeRoot.currentState == R.id.start) {
                binding.homeRoot.transitionToEnd()
            }

            currentAnimalTypes = checkedIds
                .mapNotNull { id -> group.findViewById<Chip>(id)?.text?.dropLast(1)?.toString() }
                .toMutableList()
                .takeIf { it.isNotEmpty() }

            pages = 1
            petListAdapter.clearData()
            loadPets(
                pages,
                binding.searchInput.text.toString().trim(),
                currentListType,
                currentAnimalTypes,
                currentMinPrice,
                currentMaxPrice
            )
        }

        binding.adoptionCard.setOnClickListener {

        }

        binding.homeRoot.setTransitionListener(
            object : MotionLayout.TransitionListener {
                override fun onTransitionStarted(motionLayout: MotionLayout?, startId: Int, endId: Int) {
                    return
                }
                override fun onTransitionChange(motionLayout: MotionLayout?, startId: Int, endId: Int, progress: Float) {
                    return
                }
                override fun onTransitionCompleted(motionLayout: MotionLayout?, currentId: Int) {
                    if (currentId == R.id.start) {
                        navigationContainer.animate()
                            .translationY(0f)
                            .setDuration(250)
                            .start()
                    }
                    if (currentId == R.id.end) {
                        navigationContainer.animate()
                            .translationY(500f)
                            .setDuration(250)
                            .start()
                    }
                }
                override fun onTransitionTrigger(motionLayout: MotionLayout?, triggerId: Int, positive: Boolean, progress: Float) {
                    return
                }
            }
        )

        binding.searchInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.homeRoot.transitionToEnd()
            }
        }

        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(char: CharSequence?, start: Int, before: Int, count: Int) {
                if (binding.searchInput.text.toString().trim() != "") {
                    binding.recommendedWrapper.visibility = View.GONE
                } else {
                    binding.recommendedWrapper.visibility = View.VISIBLE
                }
                pages = 1
                petListAdapter.clearData()
                if (isLoading) return
                loadPets(
                    pages,
                    binding.searchInput.text.toString().trim(),
                    currentListType,
                    currentAnimalTypes,
                    currentMinPrice,
                    currentMaxPrice
                )
            }

            override fun afterTextChanged(p0: Editable?) {}
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        })

        binding.filterBtn.setOnClickListener {
            val bundleFilterData = Bundle().apply {
                putString("listType", currentListType)
                putStringArrayList(
                    "animalTypes",
                    ArrayList(currentAnimalTypes?: emptyList())
                )
                currentMinPrice?.let {
                    putDouble("minPrice", it)
                }
                currentMaxPrice?.let {
                    putDouble("maxPrice", it)
                }
            }
            BackdropFilterFragmentShp().apply {
                arguments = bundleFilterData
            }.show(
                childFragmentManager,
                "BackdropFilter"
            )
        }

        binding.homeNestedScroll.setOnScrollChangeListener { view, i, scrollY, i2, i3 ->
            if (isLoading) return@setOnScrollChangeListener
            if (pages >= pageCount) return@setOnScrollChangeListener
            val child = binding.homeNestedScroll.getChildAt(0)
            Log.d("SCROLLLL", "${scrollY + view.height}:${child.measuredHeight - 200}")

            if (scrollY + view.height >= child.measuredHeight - 200) {
                Log.d("SCROLLLL", "${scrollY + view.height}:${child.measuredHeight - 200}")
                pages++

                loadPets(
                    pages,
                    binding.searchInput.text.toString().trim(),
                    currentListType,
                    currentAnimalTypes,
                    currentMinPrice,
                    currentMaxPrice
                )
            }
        }

        childFragmentManager.setFragmentResultListener(
            "save_filter",
            viewLifecycleOwner
        ) { _, bundle ->
            pages = 1
            petListAdapter.clearData()
            val minPrice = if (bundle.containsKey("minPrice")) bundle.getDouble("minPrice") else null
            val maxPrice = if (bundle.containsKey("maxPrice")) bundle.getDouble("maxPrice") else null
            currentListType = bundle.getString("listType")
            currentAnimalTypes = bundle.getStringArrayList("animalTypes")
            currentMinPrice = minPrice
            currentMaxPrice = maxPrice
            loadPets(
                pages,
                binding.searchInput.text.toString().trim(),
                bundle.getString("listType"),
                bundle.getStringArrayList("animalTypes"),
                minPrice,
                maxPrice
            )
        }
    }

    fun loadUsersName() {
        lifecycleScope.launch {
            try {
                val response = apiCall.getUsersName()
                if (response.isSuccessful) {
//                    binding.greetingText.text = "Hello ${response.body()!!.string()}"
                }
            } catch (e: HttpException) {

            } catch (e: Exception) {

            } finally {

            }
        }
    }

    fun loadRecommendPets() {
        lifecycleScope.launch {
            try {
                val response = apiCall.getUserRecommendation()
                Log.d("RECOMMEND", response.toString())
                if (response.isSuccessful) {
                    petRecommendAdapter = PetRecommendAdapter(response.body()!!, lifecycleScope,
                        object : PetItemIdListener {
                            override fun onItemClickInfo(petId: Int?) {
                                val intent = Intent(requireActivity(), DetailPetActivity::class.java)
                                intent.putExtra("petId", petId)
                                startActivity(intent)
                            }
                            override fun onItemClickUnLike(petId: Int?, unLike: Boolean) {}
                        }
                    )
                    binding.featuredPets.adapter = petRecommendAdapter
                }
            } catch (e: HttpException) {

            } catch (e: Exception) {

            } finally {

            }
        }
    }

    fun loadPets(
        page: Int,
        searchQ: String? = null,
        listType: String? = null,
        slAnimalType: List<String>? = null,
        min: Double? = null,
        max: Double? = null
    ) {
        lifecycleScope.launch {
            try {
                isLoading = true
                val response = apiCall.getPets(page, searchQ, listType, slAnimalType, min, max)
                if (response.isSuccessful) {
                    pageCount = (response.body()!!.total + perPageLimit - 1 ) / perPageLimit
                    petListAdapter.updateData(response.body()!!.data)
                    Log.d("SUCCEED", "${response.body()!!.data}")
                }
            } catch (e: HttpException) {
                Log.d("PET FAILED", "Something Happen... See ${e.response()}")
            } catch (e: Exception) {
                Log.d("PET FAILED", "Something Happen At", e)
            } finally {
                isLoading = false
            }
        }
    }
}
