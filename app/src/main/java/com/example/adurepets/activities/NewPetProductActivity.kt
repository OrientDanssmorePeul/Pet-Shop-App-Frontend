package com.example.adurepets.activities

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.forEach
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.enums.PetSupplyType
import com.example.adurepets.models.PetProduct
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody.Part
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.ByteArrayOutputStream
import java.io.FileDescriptor
import kotlin.collections.forEach

class NewPetProductActivity : AppCompatActivity() {
    val supplyTypes = listOf(
        PetSupplyType.FOOD_AND_TREATS,
        PetSupplyType.HEALTHCARE,
        PetSupplyType.ACCESSORIES,
        PetSupplyType.HYGIENE   
    )
    val petTypes = listOf(
        "DOG",
        "CAT",
        "AQUATIC",
        "REPTILE",
        "BIRD",
        "RODENT",
        "OTHER"
    )

    private lateinit var apiCall: ApiService
    private lateinit var dropdownPetSupplyType: AutoCompleteTextView
    private var listOfUri = mutableListOf<Uri>()
    private lateinit var petTypeChipGroup: ChipGroup
    private lateinit var imagePreviewContainer: LinearLayout

    private val pickOne = registerForActivityResult(
        PickVisualMedia()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        val urlList = listOf(uri)
        uploadImg(urlList)
    }

    private val pickTwo = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(2)
    ) { uris ->
        uploadImg(uris)
    }

    private val pickThree = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(3)
    ) { uris ->
        uploadImg(uris)
    }

    private var currentMaxItem = 3
    private var currentMaxImage = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_new_pet_product)
        window.statusBarColor = "#4C9A92".toColorInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainScrollable)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            WindowInsetsCompat.CONSUMED
        }

        apiCall = RetrofitInstance.getApi(this)
        val productTitle= findViewById<TextInputEditText>(R.id.productTitle)
        val productPrice = findViewById<TextInputEditText>(R.id.productPrice)
        val productStock = findViewById<TextInputEditText>(R.id.productStock)
        val productDescription = findViewById<TextInputEditText>(R.id.productDescription)
        val photoPickerBtn = findViewById<MaterialButton>(R.id.photoPickerBtn)
        val creationLoadingImg = findViewById<ImageView>(R.id.creationLoadingImg)
        imagePreviewContainer = findViewById(R.id.imagePreviewContainer)

        val addProductBtn = findViewById<MaterialButton>(R.id.addProductBtn)

        dropdownPetSupplyType = findViewById(R.id.dropdownPetSupplyType)
        petTypeChipGroup = findViewById(R.id.petTypeChipGroup)

        dropDownSetup()

        photoPickerBtn.setOnClickListener {
            when (currentMaxItem - currentMaxImage) {
                1 -> pickOne.launch(
                    PickVisualMediaRequest(
                        PickVisualMedia.ImageOnly
                    )
                )
                2 -> pickTwo.launch(
                    PickVisualMediaRequest(
                        PickVisualMedia.ImageOnly
                    )
                )
                3 -> pickThree.launch(
                    PickVisualMediaRequest(
                        PickVisualMedia.ImageOnly
                    )
                )
            }
        }

        addProductBtn.setOnClickListener {
            val title = productTitle.text.toString().trim()
            val supplyType = dropdownPetSupplyType.text.toString().trim()
            val petType = petTypeChipGroup.checkedChipIds
                .map { id ->
                    petTypeChipGroup.findViewById<Chip>(id).text.toString()
                }
                .joinToString(",")
                .lowercase()
            val price = productPrice.text.toString().trim()
            val stock = productStock.text.toString().trim()
            val description = productDescription.text.toString().trim()

            var valid = true

            // Product title
            if (title.isBlank()) {
                productTitle.error = "Product title is required"
                valid = false
            }

            // Product category
            if (supplyType.isBlank()) {
                dropdownPetSupplyType.error = "Please select a product category"
                valid = false
            }

            // Pet type
            if (petType.isBlank()) {
                valid = false
            }

            // Price
            if (price.isBlank()) {
                productPrice.error = "Price is required"
                valid = false
            } else {
                val priceValue = price.toDoubleOrNull()

                if (priceValue == null || priceValue < 0) {
                    productPrice.error = "Please enter a valid price"
                    valid = false
                }
            }

            // Stock
            if (stock.isBlank()) {
                productStock.error = "Stock quantity is required"
                valid = false
            } else {
                val stockValue = stock.toIntOrNull()

                if (stockValue == null || stockValue < 0) {
                    productStock.error = "Please enter a valid stock quantity"
                    valid = false
                }
            }

            // Description
            if (description.isBlank()) {
                productDescription.error = "Description is required"
                valid = false
            }

            // Don't continue if validation failed
            if (!valid) {
                return@setOnClickListener
            }
            createNewPet(
                PetProduct(
                    null,
                    null,
                    null,
                    PetSupplyType.valueOf(supplyType),
                    petType,
                    title,
                    description,
                    price.toDouble(),
                    stock.toInt(),
                    0
                )
            )
        }
    }
    fun uploadImg(uris: List<Uri>) {
        uris.forEach { uri ->

            val imageView = ImageView(this)
            imageView.layoutParams = LinearLayout.LayoutParams(
                (180 * resources.displayMetrics.density).toInt(),
                (180 * resources.displayMetrics.density).toInt()
            )
            imageView.setBackgroundColor("#EEEEEE".toColorInt())
            imageView.scaleType = ImageView.ScaleType.CENTER_CROP
            imageView.contentDescription = "Pet photo preview"
            imageView.setImageURI(uri)
            imageView.setOnClickListener {
                imagePreviewContainer.removeView(imageView)
                listOfUri.remove(uri)
                currentMaxImage -= 1
            }

            listOfUri.add(uri)
            imagePreviewContainer.addView(imageView)
            currentMaxImage += 1
            Log.d("TSSHSBHS", uri.toString())
        }
    }

    fun createNewPet(newPet: PetProduct) {
        lifecycleScope.launch {
            try {
                val response = apiCall.createNewPetProduct(newPet)
                if (response.isSuccessful) {
                    var hasImage = false
                    imagePreviewContainer.forEach { view ->
                        if (view is ImageView) {
                            hasImage = true
                            return@forEach
                        }
                    }
                    if (hasImage) {
                        var parcelFileDescriptor: ParcelFileDescriptor? = null
                        var fileDescriptor: FileDescriptor? = null
                        var image: Bitmap? = null
                        var bytesImageEncoded: ByteArray? = null
                        var imageBytes: RequestBody? = null
                        val imageFormsData = mutableListOf<Part>()

                        for (uri in listOfUri) {
                            val byteArrayOutputStream = ByteArrayOutputStream()
                            parcelFileDescriptor = this@NewPetProductActivity.contentResolver.openFileDescriptor(uri, "r")
                            fileDescriptor = parcelFileDescriptor!!.fileDescriptor
                            image = BitmapFactory.decodeFileDescriptor(fileDescriptor)
                            image.compress(Bitmap.CompressFormat.PNG, 0, byteArrayOutputStream)
                            bytesImageEncoded = byteArrayOutputStream.toByteArray()
                            imageBytes = bytesImageEncoded.toRequestBody("image/png".toMediaType())
                            imageFormsData.add(
                                Part.createFormData(
                                    "petImages",
                                    "image.png",
                                    imageBytes
                                )
                            )
                        }

                        val responseUpload = apiCall.uploadFileProduct(
                            response.body()!!.string().toInt(),
                            imageFormsData
                        )
                        Log.d("dsajkidasiojdsa", responseUpload.body()!!.string())

                        if (responseUpload.isSuccessful) {
                            Log.d("dsajkidasiojdsa", responseUpload.body()!!.string())
                        }
                    }
                }
            } catch (e: HttpException) {
                Log.d("dsajkidasiojdsa2", "", e)
            } catch (e: Exception) {
                Log.d("dsajkidasiojdsa2", "", e)
            } finally {

            }
        }
    }



    fun dropDownSetup() {
        dropdownPetSupplyType.setAdapter(
            ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                supplyTypes
            )
        )

    }
}