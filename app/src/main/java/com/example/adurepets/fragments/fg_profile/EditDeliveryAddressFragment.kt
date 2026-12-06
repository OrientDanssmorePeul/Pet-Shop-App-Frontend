
package com.example.adurepets.fragments

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.graphics.toColorInt
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

class EditDeliveryAddressFragment : Fragment() {

    private lateinit var apiCall: ApiService

    private lateinit var addressInput: TextInputEditText
    private lateinit var postalCodeInput: TextInputEditText
    private var isLoadingAddress = false

    private lateinit var addressLoadingContainer: LinearLayout
    private lateinit var addressSuggestionsContainer: LinearLayout

    private var deliveryMapView: MapView? = null
    private var deliveryMap: MapLibreMap? = null
    private var deliveryMarker: Marker? = null
    private var addressSearchJob: Job? = null
    private var isSelectingSuggestion = false
    private var isMapStyleLoaded = false
    private var pendingLocation: LatLng? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        MapLibre.getInstance(requireContext(), null, org.maplibre.android.WellKnownTileServer.MapLibre)
        return inflater.inflate(R.layout.fragment_edit_address, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        apiCall = RetrofitInstance.getApi(requireContext())
        addressInput = view.findViewById(R.id.addressInput)
        postalCodeInput = view.findViewById(R.id.postalCodeInput)
        deliveryMapView = view.findViewById(R.id.deliveryMapView)
        addressLoadingContainer = view.findViewById(R.id.addressLoadingContainer)
        addressSuggestionsContainer = view.findViewById(R.id.addressSuggestionsContainer)
        deliveryMapView?.onCreate(savedInstanceState)

        val saveBtn: MaterialButton = view.findViewById(R.id.saveAddressBtn)
        val cancelBtn: MaterialButton = view.findViewById(R.id.cancelAddressBtn)

        loadAddress()
        cancelBtn.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        saveBtn.setOnClickListener {
            saveAddress()
        }
        deliveryMapView?.getMapAsync { map ->
            deliveryMap = map
            map.setStyle(Style.Builder().fromUri("https://tiles.openfreemap.org/styles/liberty")) {
                isMapStyleLoaded = true
                val savedLocation = pendingLocation
                if (savedLocation != null) {
                    pendingLocation = null
                    updateMapLocation(savedLocation)
                } else {
                    map.cameraPosition = CameraPosition.Builder()
                        .target(LatLng(3.1390, 101.6869))
                        .zoom(12.0)
                        .build()
                }
            }
        }
        addressInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isLoadingAddress || isSelectingSuggestion) return
                val query = s.toString().trim()
                addressSearchJob?.cancel()
                addressSuggestionsContainer.removeAllViews()
                addressSuggestionsContainer.visibility = View.GONE
                addressLoadingContainer.visibility = View.GONE
                if (query.length < 5) return
                addressSearchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(700.milliseconds)
                    if (query != addressInput.text.toString().trim()) {
                        return@launch
                    }
                    addressLoadingContainer.visibility = View.VISIBLE
                    searchAddress(query)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadAddress() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = apiCall.getUserProfile()
                if (response.isSuccessful) {
                    val profile = response.body()
                    if (profile != null) {
                        isLoadingAddress = true
                        val savedAddress = profile.address ?: ""
                        addressInput.setText(savedAddress)
                        postalCodeInput.setText(profile.postalCode ?: "")
                        isLoadingAddress = false
                        if (savedAddress.isNotBlank()) {
                            searchAddress(savedAddress, showSuggestions = false)
                        }
                    }
                } else {
                    showMessage("Failed to load delivery address")
                }
            } catch (e: Exception) {
                showMessage("Unable to load delivery address")
            }
        }
    }
    private suspend fun searchAddress(query: String, showSuggestions: Boolean = true) {
        try {
            val geocoder = Geocoder(requireContext(), Locale.getDefault())
            val results = withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                geocoder.getFromLocationName(query, 5)
            }
            if (query != addressInput.text.toString().trim()) return
            addressLoadingContainer.visibility = View.GONE
            if (!results.isNullOrEmpty()) {

                if (showSuggestions) {
                    displayAddressSuggestions(results)
                } else {
                    // Use the first matching result for the saved address
                    val location = results.first()

                    updateMapLocation(
                        LatLng(
                            location.latitude,
                            location.longitude
                        )
                    )
                }

            } else {
                addressSuggestionsContainer.removeAllViews()
                addressSuggestionsContainer.visibility = View.GONE
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.e(
                "ADDRESS_SEARCH",
                "Address search failed",
                e
            )
            addressLoadingContainer.visibility = View.GONE
        }
    }

    private fun saveAddress() {
        val address = addressInput.text.toString().trim()
        val postalCode = postalCodeInput.text.toString().trim()
        if (address.isBlank()) {
            addressInput.error = "Enter your delivery address"
            return
        }
        if (postalCode.isBlank()) {
            postalCodeInput.error = "Enter your postal code"
            return
        }
        val updateColumn = hashMapOf(
            "address" to address,
            "postalCode" to postalCode
        )
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = apiCall.updateUserInfo(updateColumn)
                if (response.isSuccessful) {
                    showMessage("Delivery address updated successfully")
                    parentFragmentManager.popBackStack()
                } else {
                    showMessage("Failed to update delivery address")
                }
            } catch (e: Exception) {
                showMessage("Something went wrong")
            }
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
    private fun displayAddressSuggestions(results: List<Address>) {
        addressSuggestionsContainer.removeAllViews()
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
            addressSuggestionsContainer.addView(suggestion)
            if (index != results.lastIndex) {
                val divider = View(requireContext()).apply {
                    setBackgroundColor("#E8DED2".toColorInt())
                }
                addressSuggestionsContainer.addView(
                    divider,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                    )
                )
            }
        }
        addressSuggestionsContainer.visibility = View.VISIBLE
    }
    private fun selectAddress(address: Address) {
        val fullAddress = address.getAddressLine(0) ?: return
        addressSearchJob?.cancel()
        isSelectingSuggestion = true
        addressInput.setText(fullAddress)
        isSelectingSuggestion = false
        postalCodeInput.setText(address.postalCode ?: "")
        addressSuggestionsContainer.visibility = View.GONE
        addressLoadingContainer.visibility = View.GONE
        val location = LatLng(
            address.latitude,
            address.longitude
        )
        updateMapLocation(location)
    }
    private fun updateMapLocation(location: LatLng) {
        val map = deliveryMap ?: return
        if (!isMapStyleLoaded) {
            pendingLocation = location
            return
        }
        deliveryMarker?.let {
            map.removeMarker(it)
        }
        deliveryMarker = map.addMarker(
            MarkerOptions()
                .position(location)
                .title("Delivery location")
        )
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 16.0))
    }
    override fun onStart() {
        super.onStart()
        deliveryMapView?.onStart()
    }

    override fun onResume() {
        super.onResume()
        deliveryMapView?.onResume()
    }

    override fun onPause() {
        deliveryMapView?.onPause()
        super.onPause()
    }

    override fun onStop() {
        deliveryMapView?.onStop()
        super.onStop()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        deliveryMapView?.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        deliveryMapView?.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        addressSearchJob?.cancel()
        addressSuggestionsContainer.removeAllViews()
        deliveryMarker = null
        deliveryMap = null
        deliveryMapView?.onDestroy()
        deliveryMapView = null
        super.onDestroyView()
    }
}
