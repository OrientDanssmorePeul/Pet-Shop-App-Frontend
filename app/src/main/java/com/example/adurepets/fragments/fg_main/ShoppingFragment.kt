package com.example.adurepets.fragments.fg_main

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.forEach
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.activities.DetailPetProductActivity
import com.example.adurepets.adapters.PetProductListAdapter
import com.example.adurepets.interfaces.PetProductItemIdListener
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import kotlin.math.abs

class ShoppingFragment : Fragment(R.layout.fragment_shopping) {
    private lateinit var apiCall: ApiService
    private lateinit var petProductListAdapter: PetProductListAdapter
    private lateinit var petProductRecyclerView: RecyclerView
    private lateinit var searchInput: TextInputEditText

    private var isLoading = false
    private val perPageLimit = 10
    private var pageCount = 0
    private var pages = 1
    private var currentAnimalTypes: List<String>? = null
    private var currentPetSupplyTypes: MutableList<String>? = null
    private var searchJob: Job? = null
    private var loadJob: Job? = null
    private var isNavHidden = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        apiCall = RetrofitInstance.getApi(requireContext())

        val navigationContainer: ConstraintLayout = requireActivity().findViewById(R.id.navigationContainer)
        val petProductAppBar: AppBarLayout = view.findViewById(R.id.petProductAppBar)
        val gridButtons: GridLayout = view.findViewById(R.id.gridButtons)
        val selectedFilterGroup: ChipGroup = view.findViewById(R.id.selectedFilterGroup)
        val selectedFilterScroll: HorizontalScrollView =
            view.findViewById(R.id.selectedFilterScroll)

        petProductRecyclerView = view.findViewById(R.id.mainRecyclerView)
        searchInput = view.findViewById(R.id.searchInput)

        petProductListAdapter = PetProductListAdapter(emptyList(),
            object : PetProductItemIdListener {
                override fun onItemClickInfo(petProductId: Int?, toDelete: Boolean) {
                    val intent = Intent(requireActivity(), DetailPetProductActivity::class.java)
                    intent.putExtra("petProductId", petProductId)
                    startActivity(intent)
                }
            },
            lifecycleScope
        )
        petProductRecyclerView.adapter = petProductListAdapter

        loadPetProducts(
            page = pages,
            searchQ = searchInput.text.toString().trim(),
            petSupplyType = currentPetSupplyTypes,
            slAnimalType = currentAnimalTypes
        )

        view.findViewById<MaterialButton>(R.id.iBtnCart).setOnClickListener {
            BasketFragment().show(parentFragmentManager, "Basket")
        }

        petProductAppBar.addOnOffsetChangedListener { appBarLayout, verticalOffset ->
            val isExpanded = verticalOffset == 0
            val isCollapsed = abs(verticalOffset) >= appBarLayout.totalScrollRange

            if (isExpanded && isNavHidden) {
                isNavHidden = false
                navigationContainer.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(250)
                    .start()
            } else if (isCollapsed && !isNavHidden) {
                isNavHidden = true
                navigationContainer.animate()
                    .translationY(500f)
                    .alpha(0f)
                    .setDuration(250)
                    .start()
            }
        }

        searchInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                petProductAppBar.setExpanded(false, true)
            }
        }

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(char: CharSequence?, start: Int, before: Int, count: Int) {
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    resetAndLoad()
                }
            }

            override fun afterTextChanged(p0: Editable?) {}
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        })

        view.findViewById<ChipGroup>(R.id.categoriesWrapper).setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                petProductAppBar.setExpanded(false, true)
                petProductRecyclerView.scrollToPosition(0)
            }
            currentAnimalTypes = checkedIds
                .mapNotNull { id ->
                    group.findViewById<Chip>(id)
                        ?.text
                        ?.toString()
                        ?.dropLast(1)
                }
                .toMutableList()
                .takeIf { it.isNotEmpty() }

            resetAndLoad()
        }

        val categoryChips = mutableMapOf<String, Chip>()
        gridButtons.forEach { childView ->
            if (childView is MaterialButton) {
                val type = childView.text.toString()
                val chip = Chip(requireContext()).apply {
                    text = type
                    setTextColor(childView.textColors)
                    chipBackgroundColor = childView.backgroundTintList
                    isCloseIconVisible = true
                    visibility = View.GONE

                    setOnCloseIconClickListener {
                        currentPetSupplyTypes?.remove(type)
                        visibility = View.GONE
                        updateFilterScrollVisibility(selectedFilterGroup, selectedFilterScroll)
                        resetAndLoad()
                    }
                }
                categoryChips[type] = chip
                selectedFilterGroup.addView(chip)

                childView.setOnClickListener {
                    petProductAppBar.setExpanded(false, true)
                    petProductRecyclerView.scrollToPosition(0)

                    val list = currentPetSupplyTypes ?: mutableListOf<String>().also {
                        currentPetSupplyTypes = it
                    }
                    if (list.contains(type)) return@setOnClickListener

                    list.add(type)
                    categoryChips[type]?.visibility = View.VISIBLE
                    selectedFilterScroll.visibility = View.VISIBLE
                    resetAndLoad()
                }
            }
        }

        val layoutManager = petProductRecyclerView.layoutManager as LinearLayoutManager
        petProductRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0 || isLoading || pages >= pageCount) return

                val totalItemCount = layoutManager.itemCount
                val lastVisibleItem = layoutManager.findLastVisibleItemPosition()
                if (lastVisibleItem >= totalItemCount - 3) {
                    pages++
                    loadPetProducts(
                        page = pages,
                        searchQ = searchInput.text.toString().trim(),
                        petSupplyType = currentPetSupplyTypes,
                        slAnimalType = currentAnimalTypes
                    )
                }
            }
        })
    }

    private fun updateFilterScrollVisibility(
        chipGroup: ChipGroup,
        scrollView: HorizontalScrollView
    ) {
        var hasVisibleChip = false
        chipGroup.forEach { child ->
            if (child.visibility == View.VISIBLE) {
                hasVisibleChip = true
                return@forEach
            }
        }
        scrollView.visibility = if (hasVisibleChip) View.VISIBLE else View.GONE
    }

    private fun resetAndLoad() {
        pages = 1
        petProductListAdapter.clearData()
        loadPetProducts(
            page = pages,
            searchQ = searchInput.text.toString().trim(),
            petSupplyType = currentPetSupplyTypes,
            slAnimalType = currentAnimalTypes
        )
    }

    fun loadPetProducts(
        page: Int,
        searchQ: String,
        petSupplyType: List<String>? = null,
        slAnimalType: List<String>? = null
    ) {
        if (page == 1) {
            loadJob?.cancel()
        }
        loadJob = viewLifecycleOwner.lifecycleScope.launch {
            try {
                isLoading = true
                val response = apiCall.getPetProducts(page, searchQ, petSupplyType, slAnimalType)
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    pageCount = (body.total + perPageLimit - 1) / perPageLimit
                    petProductListAdapter.updateData(body.data)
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