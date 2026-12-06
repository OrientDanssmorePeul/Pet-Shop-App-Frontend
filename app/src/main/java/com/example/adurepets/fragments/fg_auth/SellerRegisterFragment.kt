
package com.example.adurepets.fragments.fg_auth
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.models.PetShop
import com.example.adurepets.models.Seller
import com.example.adurepets.models.SellerRegisterRequest
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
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
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

class SellerRegisterFragment : Fragment() {

    private lateinit var api: ApiService
    private var loading = false
    private lateinit var location: TextInputEditText
    private lateinit var locationLoadingContainer: LinearLayout
    private lateinit var locationSuggestionsContainer: LinearLayout
    private var locationSearchJob: Job? = null
    private var isSelectingSuggestion = false
    private var sellerMapView: MapView? = null
    private var sellerMap: MapLibreMap? = null
    private var sellerMarker: Marker? = null
    private var isMapStyleLoaded = false
    private var pendingLocation: LatLng? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        MapLibre.getInstance(requireContext(), null, org.maplibre.android.WellKnownTileServer.MapLibre)
        return inflater.inflate(R.layout.fragment_seller_register, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        api = RetrofitInstance.getApi(requireContext())
        val storeName = view.findViewById<TextInputEditText>(R.id.sellerRegisterStoreName)
        val storeNameLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterStoreNameLayout)
        location = view.findViewById(R.id.sellerRegisterLocation)
        val locationLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterLocationLayout)
        val shopDescription = view.findViewById<TextInputEditText>(R.id.sellerRegisterShopDescription)
        val shopDescriptionLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterShopDescriptionLayout)
        val sellerName = view.findViewById<TextInputEditText>(R.id.sellerRegisterName)
        val sellerNameLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterNameLayout)
        val email = view.findViewById<TextInputEditText>(R.id.sellerRegisterEmail)
        val emailLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterEmailLayout)
        val phone = view.findViewById<TextInputEditText>(R.id.sellerRegisterPhone)
        val phoneLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterPhoneLayout)
        val password = view.findViewById<TextInputEditText>(R.id.sellerRegisterPassword)
        val passwordLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterPasswordLayout)
        val confirmPassword = view.findViewById<TextInputEditText>(R.id.sellerRegisterConfirmPassword)
        val confirmPasswordLayout = view.findViewById<TextInputLayout>(R.id.sellerRegisterConfirmPasswordLayout)
        val registerButton = view.findViewById<MaterialButton>(R.id.sellerRegisterBtn)
        val loginButton = view.findViewById<TextView>(R.id.sellerRegisterLoginText)
        val loadingIcon = view.findViewById<ImageView>(R.id.sellerRegisterLoadingIcon)
        val authScreen = requireActivity().findViewById<FrameLayout>(R.id.authFrame)

        locationLoadingContainer = view.findViewById(R.id.sellerLocationLoadingContainer)
        locationSuggestionsContainer = view.findViewById(R.id.sellerLocationSuggestionsContainer)
        sellerMapView = view.findViewById(R.id.sellerRegisterMapView)
        sellerMapView?.onCreate(savedInstanceState)
        sellerMapView?.getMapAsync { map ->
            sellerMap = map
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

        loginButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.authFrame, SellerLoginFragment())
                .addToBackStack(null)
                .commit()
        }

        location.addTextChangedListener(object :
            android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isSelectingSuggestion) return
                val query = s.toString().trim()
                locationSearchJob?.cancel()
                locationSuggestionsContainer.removeAllViews()
                locationSuggestionsContainer.visibility = View.GONE
                locationLoadingContainer.visibility = View.GONE

                if (query.length < 5) return
                locationSearchJob =
                    viewLifecycleOwner.lifecycleScope.launch {
                        delay(700.milliseconds)
                        if (query != location.text.toString().trim()) {
                            return@launch
                        }
                        locationLoadingContainer.visibility = View.VISIBLE
                        searchAddress(query)
                    }
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        registerButton.setOnClickListener {
            if (loading) return@setOnClickListener
            storeNameLayout.error = null
            locationLayout.error = null
            shopDescriptionLayout.error = null
            sellerNameLayout.error = null
            emailLayout.error = null
            phoneLayout.error = null
            passwordLayout.error = null
            confirmPasswordLayout.error = null

            val strStoreName = storeName.text.toString().trim()
            val strLocation = location.text.toString().trim()
            val strShopDesc = shopDescription.text.toString().trim()
            val strSellerName = sellerName.text.toString().trim()
            val strEmail = email.text.toString().trim()
            val strPhone = phone.text.toString().trim()
            val strPassword = password.text.toString().trim()
            val strConfirmPassword = confirmPassword.text.toString().trim()

            if (strStoreName.isEmpty()) {
                storeNameLayout.error = "Please enter your store name."
                return@setOnClickListener
            }

            if (strLocation.isEmpty()) {
                locationLayout.error = "Please enter your location."
                return@setOnClickListener
            }

            if (strShopDesc.isEmpty()) {
                shopDescriptionLayout.error = "Please enter a shop description."
                return@setOnClickListener
            }

            if (!strSellerName.matches(Regex("^[\\p{L} .'-]{2,50}$"))) {
                sellerNameLayout.error = "Enter your name (2 to 50 letters)."
                return@setOnClickListener
            }

            if (strEmail.isEmpty() ||
                !Patterns.EMAIL_ADDRESS.matcher(strEmail).matches()
            ) {
                emailLayout.error = "Must be a valid email."
                return@setOnClickListener
            }

            if (!strPhone.matches(Regex("^\\+?[0-9 \\-]{7,20}$"))) {
                phoneLayout.error = "Enter a valid phone number."
                return@setOnClickListener
            }

            if (strPassword.isEmpty()) {
                passwordLayout.error = "Please enter your password."
                return@setOnClickListener
            }

            if (strConfirmPassword != strPassword) {
                confirmPasswordLayout.error = "Passwords don't match."
                return@setOnClickListener
            }

            val seller = Seller(
                email = strEmail,
                password = strPassword,
                name = strSellerName,
                phoneNumber = strPhone
            )
            val petShop = PetShop(
                name = strStoreName,
                location = strLocation,
                shopDescription = strShopDesc
            )

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    loading = true
                    loadingIcon.visibility = View.VISIBLE
                    registerButton.text = ""
                    val response = api.sellerRegister(
                        SellerRegisterRequest(seller, petShop)
                    )
                    if (response.isSuccessful) {
                        Snackbar.make(
                            authScreen,
                            "Seller Account Created Successfully!",
                            Snackbar.LENGTH_SHORT
                        )
                            .setBackgroundTint(resources.getColor(R.color.primary))
                            .setTextColor(resources.getColor(R.color.white))
                            .show()

                        parentFragmentManager.beginTransaction()
                            .replace(R.id.authFrame, SellerLoginFragment())
                            .addToBackStack(null)
                            .commit()

                    } else if (response.code() == 400 ||
                        response.code() == 409
                    ) {
                        Snackbar.make(
                            authScreen,
                            "Seller Email Already Exists",
                            Snackbar.LENGTH_SHORT
                        )
                            .setBackgroundTint(resources.getColor(R.color.error_red))
                            .setTextColor(resources.getColor(R.color.white))
                            .show()

                    } else {
                        Snackbar.make(
                            authScreen,
                            "Registration failed. Please try again.",
                            Snackbar.LENGTH_SHORT
                        )
                            .setBackgroundTint(resources.getColor(R.color.error_red))
                            .setTextColor(resources.getColor(R.color.white))
                            .show()
                    }
                } catch (e: Exception) {
                    Log.e("SellerRegister", "Registration failed", e)
                    Snackbar.make(
                        authScreen,
                        "Network error during registration",
                        Snackbar.LENGTH_SHORT
                    )
                        .setBackgroundTint(resources.getColor(R.color.error_red))
                        .setTextColor(resources.getColor(R.color.white))
                        .show()

                } finally {
                    loading = false
                    loadingIcon.visibility = View.GONE
                    registerButton.text = "Register Store"
                }
            }
        }
    }

    // Search address using Geocoder
    private suspend fun searchAddress(query: String) {
        try {
            val geocoder = Geocoder(requireContext(), Locale.getDefault())
            val results = withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                geocoder.getFromLocationName(query, 5)
            }
            if (query != location.text.toString().trim()) return
            locationLoadingContainer.visibility = View.GONE
            if (!results.isNullOrEmpty()) {
                displayAddressSuggestions(results)
            } else {
                locationSuggestionsContainer.removeAllViews()
                locationSuggestionsContainer.visibility = View.GONE
            }
        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            Log.e("SELLER_LOCATION", "Location search failed", e)
            locationLoadingContainer.visibility = View.GONE
            locationSuggestionsContainer.visibility = View.GONE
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
                val padding = (16 * resources.displayMetrics.density).toInt()
                setPadding(padding, padding * 7 / 8, padding, padding * 7 / 8)
                gravity = Gravity.CENTER_VERTICAL
                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                }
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
                        (1 * resources.displayMetrics.density).toInt()
                    )
                )
            }
        }
        locationSuggestionsContainer.visibility = View.VISIBLE
    }
    private fun selectAddress(address: Address) {
        val fullAddress = address.getAddressLine(0) ?: return
        locationSearchJob?.cancel()
        isSelectingSuggestion = true
        location.setText(fullAddress)
        isSelectingSuggestion = false
        locationSuggestionsContainer.visibility = View.GONE
        locationLoadingContainer.visibility = View.GONE

        val selectedLocation = LatLng(address.latitude, address.longitude)
        updateMapLocation(selectedLocation)
    }
    private fun updateMapLocation(location: LatLng) {
        val map = sellerMap
        if (map == null || !isMapStyleLoaded) {
            pendingLocation = location
            return
        }
        sellerMarker?.let {
            map.removeMarker(it)
        }
        sellerMarker = map.addMarker(
            MarkerOptions()
                .position(location)
                .title("Store location")
        )
        map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(
                location,
                16.0
            )
        )
    }

    override fun onStart() {
        super.onStart()
        sellerMapView?.onStart()
    }
    override fun onResume() {
        super.onResume()
        sellerMapView?.onResume()
    }
    override fun onPause() {
        sellerMapView?.onPause()
        super.onPause()
    }
    override fun onStop() {
        sellerMapView?.onStop()
        super.onStop()
    }
    override fun onLowMemory() {
        super.onLowMemory()
        sellerMapView?.onLowMemory()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        sellerMapView?.onSaveInstanceState(outState)
    }
    override fun onDestroyView() {
        locationSearchJob?.cancel()
        locationSuggestionsContainer.removeAllViews()
        sellerMarker = null
        sellerMap = null
        isMapStyleLoaded = false
        pendingLocation = null
        sellerMapView?.onDestroy()
        sellerMapView = null
        super.onDestroyView()
    }
}
