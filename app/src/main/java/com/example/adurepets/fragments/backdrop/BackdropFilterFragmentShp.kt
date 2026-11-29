package com.example.adurepets.fragments.backdrop

import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import com.example.adurepets.R
import com.example.adurepets.enums.AnimalType
import com.example.adurepets.enums.ListingType
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import androidx.core.graphics.drawable.toDrawable

class BackdropFilterFragmentShp: DialogFragment(R.layout.backdrop_fragment_filter_option_shp) {

    private lateinit var shpForAdoption: MaterialCardView
    private lateinit var forAdoptTickIndicator: ImageView
    private lateinit var shpFromPetShop: MaterialCardView
    private lateinit var forSaleTickIndicator: ImageView
    private lateinit var minPrice: TextInputEditText
    private lateinit var maxPrice: TextInputEditText
    private val animalTypes: MutableList<String> = mutableListOf()
    private var listType = ""

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            dialog?.setCanceledOnTouchOutside(true)
            val view = requireView()
            view.post {
                view.translationY = view.height.toFloat()

                view.animate()
                    .translationY(0f)
                    .setDuration(300)
                    .start()
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val closeAreaView: View = view.findViewById(R.id.outsideArea)
        shpForAdoption = view.findViewById(R.id.shpForAdoption)
        forAdoptTickIndicator = view.findViewById(R.id.forAdoptTickIndicator)
        shpFromPetShop = view.findViewById(R.id.shpFromPetShop)
        forSaleTickIndicator = view.findViewById(R.id.forSaleTickIndicator)
        minPrice = view.findViewById(R.id.minPrice)
        maxPrice = view.findViewById(R.id.maxPrice)
        val clearFilterText: TextView = view.findViewById(R.id.clearFilterText)
        val applyFilterBtn: MaterialButton = view.findViewById(R.id.applyFilterBtn)


        reloadFilter()


        closeAreaView.setOnClickListener {
            closeWithAnimation()
        }

        clearFilterText.setOnClickListener {
            animalTypes.clear()
            listType = ""
            minPrice.setText("")
            maxPrice.setText("")
            shpForAdoption.isChecked = false
            shpFromPetShop.isChecked = false
            forAdoptTickIndicator.setImageResource(0)
            forSaleTickIndicator.setImageResource(0)
        }

        shpForAdoption.setOnClickListener {
            if (shpForAdoption.isChecked) {
                shpForAdoption.isChecked = false
                forAdoptTickIndicator.setImageResource(0)
                listType = ""
            } else {
                shpForAdoption.isChecked = true
                shpFromPetShop.isChecked = false

                forAdoptTickIndicator.setImageResource(R.drawable.ic_check)
                forSaleTickIndicator.setImageResource(0)

                listType = "For Adoption"
            }
        }

        shpFromPetShop.setOnClickListener {
            if (shpFromPetShop.isChecked) {
                shpFromPetShop.isChecked = false
                forSaleTickIndicator.setImageResource(0)
                listType = ""
            } else {
                shpFromPetShop.isChecked = true
                shpForAdoption.isChecked = false

                forSaleTickIndicator.setImageResource(R.drawable.ic_check)
                forAdoptTickIndicator.setImageResource(0)

                listType = "For Sale"
            }
        }

        applyFilterBtn.setOnClickListener {
            val minPriceValue = minPrice.text?.toString()?.toDoubleOrNull()
            val maxPriceValue = maxPrice.text?.toString()?.toDoubleOrNull()

            val result = Bundle().apply {
                if (listType != "") putString("listType", listType)
                if (minPriceValue != null) putDouble("minPrice", minPriceValue)
                if (maxPriceValue != null) putDouble("maxPrice", maxPriceValue)
            }

            parentFragmentManager.setFragmentResult(
                "save_filter",
                result
            )
            closeWithAnimation()
        }
    }

    override fun onCancel(dialog: DialogInterface) {
        closeWithAnimation()
    }

    fun closeWithAnimation() {
        val view = requireView()

        view.animate()
            .translationY(view.height.toFloat())
            .setDuration(300)
            .withEndAction {
                dismiss()
            }
            .start()
    }

    fun reloadFilter() {
        val listType = arguments?.getString("listType", "") ?: ""
        val minPriceValue = arguments?.let {
            if (it.containsKey("minPrice")) it.getDouble("minPrice") else null
        }
        val maxPriceValue = arguments?.let {
            if (it.containsKey("maxPrice")) it.getDouble("maxPrice") else null
        }

        when (listType) {
            "For Adoption" -> {
                shpForAdoption.isChecked = true
                shpFromPetShop.isChecked = false

                forAdoptTickIndicator.setImageResource(R.drawable.ic_check)
                forSaleTickIndicator.setImageResource(0)
            }
            "For Sale" -> {
                shpFromPetShop.isChecked = true
                shpForAdoption.isChecked = false

                forSaleTickIndicator.setImageResource(R.drawable.ic_check)
                forAdoptTickIndicator.setImageResource(0)
            }
            else -> {
                shpForAdoption.isChecked = false
                shpFromPetShop.isChecked = false

                forAdoptTickIndicator.setImageResource(0)
                forSaleTickIndicator.setImageResource(0)
            }
        }

        minPrice.setText(minPriceValue?.toString() ?: "")
        maxPrice.setText(maxPriceValue?.toString() ?: "")
    }
}