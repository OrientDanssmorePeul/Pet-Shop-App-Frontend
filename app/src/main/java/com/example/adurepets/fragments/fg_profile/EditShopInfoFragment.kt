
package com.example.adurepets.fragments.fg_profile

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.graphics.toColorInt
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

class EditShopInfoFragment : Fragment() {

    private lateinit var apiCall: ApiService
    private lateinit var locationInput: TextInputEditText
    private lateinit var locationLoadingContainer: LinearLayout
    private lateinit var locationSuggestionsContainer: LinearLayout
    private var locationSearchJob: Job? = null
    private var isSelectingSuggestion = false
    private var locationMapView: MapView? = null
    private var locationMap: MapLibreMap? = null
    private var locationMarker: Marker? = null
    private var isMapStyleLoaded = false
    private var pendingLocation: LatLng? = null
    private val mapStyleUrl = "https://tiles.openfreemap.org/styles/liberty"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        MapLibre.getInstance(requireContext(), null, org.maplibre.android.WellKnownTileServer.MapLibre)
        return inflater.inflate(R.layout.fragment_edit_shop_info, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.isClickable = true
        apiCall = RetrofitInstance.getApi(requireContext())

        locationInput = view.findViewById(R.id.shopLocationInput)
        locationLoadingContainer = view.findViewById(R.id.locationLoadingContainer)
        locationSuggestionsContainer = view.findViewById(R.id.locationSuggestionsContainer)

        val nameLayout = view.findViewById<TextInputLayout>(R.id.shopNameLayout)
        val nameInput = view.findViewById<TextInputEditText>(R.id.shopNameInput)
        val descriptionInput = view.findViewById<TextInputEditText>(R.id.shopDescriptionInput)
        val saveBtn = view.findViewById<MaterialButton>(R.id.saveShopBtn)
        val cancelBtn = view.findViewById<MaterialButton>(R.id.cancelShopBtn)

        view.findViewById<ImageButton>(R.id.shopBackButton)
            .setOnClickListener {
                parentFragmentManager.popBackStack()
            }
        cancelBtn.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        locationMapView = view.findViewById(R.id.locationMapView)
        locationMapView?.onCreate(savedInstanceState)
        locationMapView?.getMapAsync { map ->
            locationMap = map
            map.setStyle(Style.Builder().fromUri(mapStyleUrl)) {
                isMapStyleLoaded = true
                val savedLocation = pendingLocation
                if (savedLocation != null) {
                    updateMapLocation(savedLocation)
                    pendingLocation = null
                } else {
                    map.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(3.1390, 101.6869),
                            12.0
                        )
                    )
                }
            }
        }

        locationInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isSelectingSuggestion) return
                val query = s.toString().trim()
                locationSearchJob?.cancel()
                if (query.length < 5) {
                    locationLoadingContainer.visibility = View.GONE
                    locationSuggestionsContainer.visibility = View.GONE
                    return
                }
                locationSuggestionsContainer.visibility = View.GONE
                locationLoadingContainer.visibility = View.VISIBLE
                locationSearchJob =
                    viewLifecycleOwner.lifecycleScope.launch {
                        delay(700.milliseconds)
                        searchAddress(query)
                    }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        loadShop(nameInput, locationInput, descriptionInput)
        saveBtn.setOnClickListener {

            val name = nameInput.text.toString().trim()
            val location = locationInput.text.toString().trim()
            val description = descriptionInput.text.toString().trim()

            nameLayout.error = null

            if (name.isEmpty()) {
                nameLayout.error = "Shop name is required"
                return@setOnClickListener
            }

            val changes = hashMapOf(
                "name" to name,
                "location" to location,
                "shopDescription" to description
            )

            saveBtn.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {

                try {
                    val response = apiCall.updateSellerShop(changes)

                    if (response.isSuccessful) {

                        Toast.makeText(
                            requireContext(),
                            "Shop info updated",
                            Toast.LENGTH_SHORT
                        ).show()

                        parentFragmentManager.popBackStack()

                    } else {

                        val body =
                            response.errorBody()?.string().orEmpty()

                        Log.d(
                            "EditShopInfo",
                            "Failed ${response.code()}: $body"
                        )

                        val msg =
                            if (response.code() >= 500) {
                                "Server error. Please try again."
                            } else {
                                body.ifBlank { "Update failed" }
                            }

                        Toast.makeText(
                            requireContext(),
                            msg,
                            Toast.LENGTH_LONG
                        ).show()
                    }

                } catch (e: Exception) {

                    Log.d("EditShopInfo", "Update error", e)

                    Toast.makeText(
                        requireContext(),
                        "Network error. Check your connection.",
                        Toast.LENGTH_LONG
                    ).show()

                } finally {
                    saveBtn.isEnabled = true
                }
            }
        }
    }

    private fun loadShop(
        nameInput: TextInputEditText,
        locationInput: TextInputEditText,
        descriptionInput: TextInputEditText
    ) {

        viewLifecycleOwner.lifecycleScope.launch {

            try {

                val response = apiCall.getSellerShop()

                if (response.isSuccessful) {

                    response.body()?.let { shop ->

                        nameInput.setText(shop.name.orEmpty())

                        val savedLocation = shop.location.orEmpty()

                        // Avoid triggering the TextWatcher here.
                        isSelectingSuggestion = true
                        locationInput.setText(savedLocation)
                        isSelectingSuggestion = false

                        descriptionInput.setText(
                            shop.shopDescription.orEmpty()
                        )

                        // Resolve the saved address and move the map.
                        if (savedLocation.isNotBlank()) {

                            locationSearchJob?.cancel()

                            locationSearchJob =
                                viewLifecycleOwner.lifecycleScope.launch {
                                    searchAddress(
                                        savedLocation,
                                        showSuggestions = false
                                    )
                                }
                        }
                    }
                }

            } catch (e: Exception) {

                Log.d("EditShopInfo", "Load shop failed", e)
            }
        }
    }
    private suspend fun searchAddress(
        query: String,
        showSuggestions: Boolean = true
    ) {

        try {

            val geocoder = Geocoder(
                requireContext(),
                Locale.getDefault()
            )

            val results = withContext(Dispatchers.IO) {

                @Suppress("DEPRECATION")
                geocoder.getFromLocationName(query, 5)
            }

            // Ignore outdated search results.
            if (query != locationInput.text.toString().trim()) {
                return
            }

            if (showSuggestions) {

                displayAddressSuggestions(
                    results.orEmpty()
                )

            } else {

                // When loading an existing shop, use the first result
                // to position the map without showing suggestions.
                val firstResult = results?.firstOrNull()

                if (firstResult != null) {

                    updateMapLocation(
                        LatLng(
                            firstResult.latitude,
                            firstResult.longitude
                        )
                    )
                }
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            Log.d("EditShopInfo", "Address search failed", e)

            if (query == locationInput.text.toString().trim()) {
                locationSuggestionsContainer.removeAllViews()
                locationSuggestionsContainer.visibility = View.GONE
            }

        } finally {

            if (query == locationInput.text.toString().trim()) {
                locationLoadingContainer.visibility = View.GONE
            }
        }
    }

    private fun displayAddressSuggestions(results: List<Address>) {
        locationSuggestionsContainer.removeAllViews()
        results.forEachIndexed { index, address ->
            val fullAddress = address.getAddressLine(0) ?: return@forEachIndexed
            val suggestion = TextView(requireContext()).apply {
                text = fullAddress
                textSize = 14f
                setTextColor("#3A332D".toColorInt())
                setPadding(16, 14, 16, 14)
                gravity = Gravity.CENTER_VERTICAL
                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                }
                compoundDrawablePadding = 12
                setOnClickListener {
                    selectAddress(address)
                }
            }
            locationSuggestionsContainer.addView(suggestion)
            if (index != results.lastIndex) {
                val divider = View(requireContext()).apply {
                    setBackgroundColor("#E8DED2".toColorInt())
                }
                locationSuggestionsContainer.addView(
                    divider,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                    )
                )
            }
        }
        locationSuggestionsContainer.visibility = View.VISIBLE
    }
    private fun selectAddress(address: Address) {
        val selectedAddress = address.getAddressLine(0) ?: return
        locationSearchJob?.cancel()
        isSelectingSuggestion = true
        locationInput.setText(selectedAddress)
        locationInput.setSelection(selectedAddress.length)
        isSelectingSuggestion = false
        locationLoadingContainer.visibility = View.GONE
        locationSuggestionsContainer.visibility = View.GONE
        updateMapLocation(
            LatLng(
                address.latitude,
                address.longitude
            )
        )
    }

    private fun updateMapLocation(location: LatLng) {
        val map = locationMap
        if (map == null || !isMapStyleLoaded) {
            pendingLocation = location
            return
        }
        locationMarker?.let {
            map.removeMarker(it)
        }
        locationMarker = map.addMarker(MarkerOptions().position(location).title("Shop location"))
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 16.0))
    }

    override fun onStart() {
        super.onStart()
        locationMapView?.onStart()
    }
    override fun onResume() {
        super.onResume()
        locationMapView?.onResume()
    }
    override fun onPause() {
        locationMapView?.onPause()
        super.onPause()
    }
    override fun onStop() {
        locationMapView?.onStop()
        super.onStop()
    }
    override fun onLowMemory() {
        super.onLowMemory()
        locationMapView?.onLowMemory()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        locationMapView?.onSaveInstanceState(outState)
        super.onSaveInstanceState(outState)
    }
    override fun onDestroyView() {
        locationSearchJob?.cancel()
        locationSearchJob = null
        locationSuggestionsContainer.removeAllViews()
        locationMarker = null
        locationMap = null
        isMapStyleLoaded = false
        pendingLocation = null
        locationMapView?.onDestroy()
        locationMapView = null
        super.onDestroyView()
    }
}
