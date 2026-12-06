
package com.example.adurepets.activities

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.FragmentContainerView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.adapters.PetImageListAdapter
import com.example.adurepets.fragments.fg_main.CustomerChatFragment
import com.example.adurepets.models.Pet
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DetailPetActivity : AppCompatActivity() {

    private lateinit var api: ApiService
    private lateinit var petInfo: Pet
    private lateinit var loadingScreen: LinearLayout
    private lateinit var noImg: ImageView
    private lateinit var petImages: RecyclerView
    private lateinit var petNameDtl: TextView
    private lateinit var petBreedDtl: TextView
    private lateinit var petGenderDtl: TextView
    private lateinit var petDobDtl: TextView
    private lateinit var petListTypeDtl: TextView
    private lateinit var petAnimalTypeDtl: TextView
    private lateinit var petAvailableDtl: TextView
    private lateinit var petPriceDtl: TextView
    private lateinit var petDescpDtl: TextView
    private lateinit var addBasketButton: ImageButton
    private var isLiked = false
    private lateinit var detailScroll: NestedScrollView
    private lateinit var sellerContactCard: MaterialCardView
    private lateinit var sellerContactName: TextView
    private lateinit var sellerContactEmail: TextView
    private lateinit var sellerContactPhone: TextView
    private lateinit var contactSellerBtn: MaterialButton
    private lateinit var copyEmailBtn: MaterialButton
    private lateinit var copyPhoneBtn: MaterialButton
    private lateinit var callSellerBtn: MaterialButton
    private lateinit var emailSellerBtn: MaterialButton
    private var sellerEmail: String? = null
    private var sellerPhone: String? = null


    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_pet_detail)
        window.statusBarColor = "#8B5E3C".toColorInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            WindowInsetsCompat.CONSUMED
        }

        val backButton: ImageView = findViewById(R.id.backBtn)
        loadingScreen = findViewById(R.id.loadingScreen)
        noImg = findViewById(R.id.noImg)
        petImages = findViewById(R.id.petImages)
        petNameDtl = findViewById(R.id.petNameDtl)
        petBreedDtl = findViewById(R.id.petBreedDtl)
        petGenderDtl = findViewById(R.id.petGenderDtl)
        petDobDtl = findViewById(R.id.petDobDtl)
        petListTypeDtl = findViewById(R.id.petListTypeDtl)
        petAnimalTypeDtl = findViewById(R.id.petAnimalTypeDtl)
        petAvailableDtl = findViewById(R.id.petAvailableDtl)
        petPriceDtl = findViewById(R.id.petPriceDtl)
        petDescpDtl = findViewById(R.id.petDescpDtl)
        addBasketButton = findViewById(R.id.add_basket_button)
        detailScroll = findViewById(R.id.detailScroll)
        sellerContactCard = findViewById(R.id.sellerContactCard)
        sellerContactName = findViewById(R.id.sellerContactName)
        sellerContactEmail = findViewById(R.id.sellerContactEmail)
        sellerContactPhone = findViewById(R.id.sellerContactPhone)
        contactSellerBtn = findViewById(R.id.contactSellerBtn)
        copyEmailBtn = findViewById(R.id.copyEmailBtn)
        copyPhoneBtn = findViewById(R.id.copyPhoneBtn)
        callSellerBtn = findViewById(R.id.callSellerBtn)
        emailSellerBtn = findViewById(R.id.emailSellerBtn)
        api = RetrofitInstance.getApi(this)
        update()

        backButton.setOnClickListener {
            if (supportFragmentManager.backStackEntryCount > 0) {
                supportFragmentManager.popBackStack()
            } else {
                finish()
            }
        }
        addBasketButton.setOnClickListener {
            toggleLikeButton()
            val petId = intent.getIntExtra("petId", 0)
            addToLikedPets(petId)
        }
        contactSellerBtn.setOnClickListener {
            detailScroll.post {
                if (sellerContactCard.visibility == View.VISIBLE) {
                    detailScroll.smoothScrollTo(0, sellerContactCard.topRelativeTo(detailScroll))
                } else {
                    Log.d("SELLER", "Seller contact is not available yet")
                }
            }
        }

        copyEmailBtn.setOnClickListener {
            sellerEmail?.let {
                copyToClipboard("Seller email", it)
            }
        }

        copyPhoneBtn.setOnClickListener {
            sellerPhone?.let {
                copyToClipboard("Seller phone", it)
            }
        }

        callSellerBtn.setOnClickListener {
            sellerPhone?.let { phone ->
                val intent = Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse("tel:$phone")
                )

                startActivity(intent)
            }
        }

        emailSellerBtn.setOnClickListener {
            sellerEmail?.let { email ->
                val intent = Intent(
                    Intent.ACTION_SENDTO,
                    Uri.parse("mailto:$email")
                )

                startActivity(intent)
            }
        }
        findViewById<MaterialButton>(R.id.chatSellerBtn).setOnClickListener {
            val currentSellerId = petInfo.sellerId
            val currentPetId = petInfo.id
            if (currentSellerId != null && currentPetId != null) {
                val fragment = CustomerChatFragment().apply {
                    arguments = Bundle().apply {
                        putInt("sellerId", currentSellerId)
                        putInt("petId", currentPetId)
                        putString("sellerName", sellerContactName.text.toString())
                        putString("petName", petNameDtl.text.toString())
                        putString("petBreed", petBreedDtl.text.toString())
                    }
                }
                detailScroll.visibility = View.GONE
                findViewById<LinearLayout>(R.id.contactBar).visibility = View.GONE
                findViewById<FragmentContainerView>(R.id.chatFragmentContainer).visibility = View.VISIBLE
                supportFragmentManager.beginTransaction()
                    .replace(R.id.chatFragmentContainer, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        }
        supportFragmentManager.addOnBackStackChangedListener {
            val showingChat = supportFragmentManager.backStackEntryCount > 0
            findViewById<FragmentContainerView>(R.id.chatFragmentContainer).visibility= if (showingChat) View.VISIBLE else View.GONE
            detailScroll.visibility = if (showingChat) View.GONE else View.VISIBLE
            findViewById<LinearLayout>(R.id.contactBar).visibility = if (showingChat) View.GONE else View.VISIBLE
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun update() {
        lifecycleScope.launch {
            try {
                loadingScreen.visibility = View.VISIBLE
                val petId = intent.getIntExtra("petId", 0)
                if (petId == 0) {
                    Log.e("PETDETAIL", "Invalid pet ID")
                    return@launch
                }
                val response = api.getOnePet(petId)
                if (!response.isSuccessful) {
                    Log.e("PETDETAIL", "Pet request failed: ${response.code()}")
                    return@launch
                }
                petInfo = response.body() ?: return@launch
                petInfo.sellerId?.let { id ->
                    loadSellerContact(id)
                }
                val response2 = api.getImagePet(petId)
                if (response2.isSuccessful) {

                    val images = response2.body().orEmpty()
                    if (images.isEmpty()) {
                        noImg.visibility = View.VISIBLE
                    } else {
                        noImg.visibility = View.GONE
                        petImages.adapter = PetImageListAdapter(images)
                        val snapHelper = PagerSnapHelper()
                        snapHelper.attachToRecyclerView(petImages)
                    }
                    Log.d("PETDETAIL", images.toString())
                }

                petInfo.let { pet ->
                    petNameDtl.text = pet.name ?: "Unknown"
                    petBreedDtl.text = pet.breed ?: "Unknown breed"

                    petGenderDtl.text = pet.gender?.toString()
                        ?.lowercase()
                        ?.replace("_", " ")
                        ?.replaceFirstChar { it.uppercase() }
                        ?: "Unknown"

                    petDobDtl.text = try {
                        pet.dateOfBirth?.let {
                            LocalDate.parse(it).format(
                                DateTimeFormatter.ofPattern("dd MMM yyyy")
                            )
                        } ?: "Unknown"
                    } catch (e: Exception) {
                        pet.dateOfBirth ?: "Unknown"
                    }

                    petListTypeDtl.text = pet.listType?.toString()
                        ?.lowercase()
                        ?.replace("_", " ")
                        ?.replaceFirstChar { it.uppercase() }
                        ?: "Unknown"

                    petAnimalTypeDtl.text = pet.animalType?.toString()
                        ?.lowercase()
                        ?.replace("_", " ")
                        ?.replaceFirstChar { it.uppercase() }
                        ?: "Unknown"

                    petPriceDtl.text = pet.price?.let {
                        "RM %.2f".format(it)
                    } ?: "Price not available"

                    petDescpDtl.text = pet.description ?: "No description available"
                    petAvailableDtl.text = if (pet.available) {
                        "Available"
                    } else {
                        "Not Available"
                    }
                }
                Log.d("PETDETAIL", response.body().toString())
            } catch (e: HttpException) {
                Log.e("PETDETAIL", "HTTP error", e)
            } catch (e: Exception) {
                Log.e("PETDETAIL", "Something happened", e)
            } finally {
                loadingScreen.visibility = View.GONE
            }
        }
    }
    private fun loadSellerContact(sellerId: Int) {
        lifecycleScope.launch {
            try {
                val response = api.getSellerContact(sellerId)
                if (!response.isSuccessful) {
                    Log.e("SELLER", "Seller request failed: ${response.code()}")
                    return@launch
                }
                val contact = response.body() ?: return@launch
                sellerContactName.text = contact.name
                    ?.takeIf { it.isNotBlank() }
                    ?: "Seller"
                sellerEmail = contact.email.takeIf {
                    it.isNotBlank()
                }
                sellerPhone = contact.phoneNumber?.takeIf {
                    it.isNotBlank()
                }
                sellerContactEmail.text = sellerEmail ?: "Email not provided"
                sellerContactPhone.text = sellerPhone ?: "Phone not provided"
                copyEmailBtn.isEnabled = sellerEmail != null
                copyPhoneBtn.isEnabled = sellerPhone != null
                callSellerBtn.isEnabled = sellerPhone != null
                emailSellerBtn.isEnabled = sellerEmail != null
                sellerContactCard.visibility = View.VISIBLE
                Log.d("SELLER", contact.toString())
            } catch (e: Exception) {
                Log.e("SELLER", "Failed to load seller contact", e)
            }
        }
    }

    private fun toggleLikeButton() {
        isLiked = !isLiked
        addBasketButton.imageTintList =
            android.content.res.ColorStateList.valueOf(
                if (isLiked) {
                    android.graphics.Color.parseColor("#FF6B81")
                } else {
                    android.graphics.Color.parseColor("#FAF9F6")
                }
            )
    }

    fun addToLikedPets(petId: Int) {
        lifecycleScope.launch {
            try {
                val response = api.newLikedPet(petId)
                if (response.isSuccessful) {
                    supportFragmentManager.setFragmentResult(
                        "basket_update",
                        bundleOf()
                    )
                } else {
                    Log.e("PETDETAIL", "Failed to add liked pet: ${response.code()}")
                }
            } catch (e: HttpException) {
                Log.e("PETDETAIL", "Liked pet HTTP error", e)
            } catch (e: Exception) {
                Log.e("PETDETAIL", "Liked pet error", e)
            }
        }
    }

    private fun View.topRelativeTo(ancestor: View): Int {
        var top = 0
        var v: View = this
        while (v !== ancestor) {
            top += v.top
            v = v.parent as View
        }
        return top
    }

    private fun copyToClipboard(label: String, text: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun inquirePet(petId: Int) {

        lifecycleScope.launch {

            try {

                val response = api.userCreateInquires(petId)

                if (response.isSuccessful) {
                    Log.d("TESTING", response.body()?.string() ?: "Inquiry successful")
                } else {
                    Log.e("TESTING", "Inquiry failed: ${response.code()}")
                }
            } catch (e: HttpException) {

                Log.e("TESTING", "Inquiry HTTP error", e)

            } catch (e: Exception) {

                Log.e("TESTING", "Inquiry error", e)
            }
        }
    }
}
