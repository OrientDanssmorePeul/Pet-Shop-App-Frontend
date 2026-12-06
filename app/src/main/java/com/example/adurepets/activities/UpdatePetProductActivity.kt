package com.example.adurepets.activities

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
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
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.ByteArrayOutputStream

class UpdatePetProductActivity : AppCompatActivity() {

    val supplyTypes = listOf(
        PetSupplyType.FOOD_AND_TREATS,
        PetSupplyType.HEALTHCARE,
        PetSupplyType.ACCESSORIES,
        PetSupplyType.HYGIENE
    )
    val petTypes = listOf("DOG", "CAT", "AQUATIC", "REPTILE", "BIRD", "RODENT", "OTHER")

    private lateinit var apiCall: ApiService

    private lateinit var dropdownPetSupplyType: AutoCompleteTextView
    private lateinit var petTypeChipGroup: ChipGroup

    private lateinit var productTitle: TextInputEditText
    private lateinit var productPrice: TextInputEditText
    private lateinit var productStock: TextInputEditText
    private lateinit var productDescription: TextInputEditText

    private lateinit var updateProductBtn: MaterialButton
    private lateinit var deleteProductBtn: MaterialButton
    private lateinit var photoPickerBtn: MaterialButton

    private lateinit var imagePreviewContainer: LinearLayout

    // Same image bookkeeping as UpdatePetActivity
    private var listOfUri = mutableListOf<Uri>()
    private var currentMaxItem = 3
    private var currentMaxImage = 0

    private val pickOne = registerForActivityResult(
        PickVisualMedia()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        uploadImg(listOf(uri))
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_update_pet_product)
        window.statusBarColor = "#4C9A92".toColorInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainScrollable)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            WindowInsetsCompat.CONSUMED
        }

        apiCall = RetrofitInstance.getApi(this)
        val petProductId = intent.getIntExtra("petProductId", 0)

        productTitle = findViewById(R.id.productTitle)
        productPrice = findViewById(R.id.productPrice)
        productStock = findViewById(R.id.productStock)
        productDescription = findViewById(R.id.productDescription)
        updateProductBtn = findViewById(R.id.updateProductBtn)
        deleteProductBtn = findViewById(R.id.deleteProductBtn)
        photoPickerBtn = findViewById(R.id.photoPickerBtn)
        imagePreviewContainer = findViewById(R.id.imagePreviewContainer)

        dropdownPetSupplyType = findViewById(R.id.dropdownPetSupplyType)
        petTypeChipGroup = findViewById(R.id.petTypeChipGroup)

        dropDownSetup()
        loadPetProduct(petProductId)
        getImages(petProductId)

        photoPickerBtn.setOnClickListener {
            when (currentMaxItem - currentMaxImage) {
                1 -> pickOne.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                2 -> pickTwo.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                3 -> pickThree.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            }
        }

        updateProductBtn.setOnClickListener {
            val title = productTitle.text.toString().trim()
            val supplyType = dropdownPetSupplyType.text.toString().trim()
            val petType = petTypeChipGroup.checkedChipIds
                .map { id -> petTypeChipGroup.findViewById<Chip>(id).text.toString() }
                .joinToString(",")
                .lowercase()
            val price = productPrice.text.toString().trim()
            val stock = productStock.text.toString().trim()
            val description = productDescription.text.toString().trim()

            var valid = true

            if (title.isBlank()) {
                productTitle.error = "Product title is required"
                valid = false
            }
            if (supplyType.isBlank()) {
                dropdownPetSupplyType.error = "Please select a product category"
                valid = false
            }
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
            if (description.isBlank()) {
                productDescription.error = "Description is required"
                valid = false
            }

            if (!valid) return@setOnClickListener

            updatePetProduct(
                petProductId,
                PetProduct(
                    null,
                    null,
                    null,
                    PetSupplyType.valueOf(supplyType.replace(" ", "_").uppercase()),
                    petType,
                    title,
                    description,
                    price.toDouble(),
                    stock.toInt(),
                    null
                )
            )
        }
        findViewById<MaterialButton>(R.id.deleteProductBtn).setOnClickListener {
            deleteOnePetProduct()
        }
    }

    fun loadPetProduct(petProductId: Int) {
        lifecycleScope.launch {
            try {
                val response = apiCall.getOnePetProduct(petProductId)
                if (response.isSuccessful) {
                    val product = response.body()
                    if (product != null) {
                        productStock.setText(product.stockQuantity?.toString() ?: "0")
                        productTitle.setText(product.title ?: "")
                        productPrice.setText("%.2f".format(product.price ?: 0.0))
                        dropdownPetSupplyType.setText(
                            product.petSupplyType.toString()
                                .lowercase()
                                .replace("_", " ")
                                .replaceFirstChar { it.uppercase() },
                            false
                        )
                        product.forPetTypes
                            ?.split(",")
                            ?.forEach { type ->
                                for (i in 0 until petTypeChipGroup.childCount) {
                                    val chip = petTypeChipGroup.getChildAt(i) as Chip
                                    if (chip.text.toString().lowercase() == type.trim().lowercase()) {
                                        chip.isChecked = true
                                    }
                                }
                            }
                        productDescription.setText(product.description ?: "")
                    }
                }
            } catch (e: HttpException) {
                Log.d("PETPRODUCT", "HTTP error", e)
            } catch (e: Exception) {
                Log.d("PETPRODUCT", "Load error", e)
            }
        }
    }

    fun uploadImg(uris: List<Uri>) {
        if (uris.isEmpty()) return

        lifecycleScope.launch {
            val petProductId = intent.getIntExtra("petProductId", 0)
            if (petProductId == 0) return@launch

            try {
                val imageFormsData = mutableListOf<MultipartBody.Part>()

                for (uri in uris) {
                    contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                        val bitmap = BitmapFactory.decodeFileDescriptor(pfd.fileDescriptor)
                        val byteArrayOutputStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
                        val imageBytes = byteArrayOutputStream.toByteArray()
                            .toRequestBody("image/png".toMediaType())

                        imageFormsData.add(
                            MultipartBody.Part.createFormData(
                                "petImages",
                                "image.png",
                                imageBytes
                            )
                        )
                    }
                }

                if (imageFormsData.isNotEmpty()) {
                    val responseUpload = apiCall.uploadFileProduct(petProductId, imageFormsData)
                    Log.d("IMAGE SUCCESS", responseUpload.toString())
                    if (responseUpload.isSuccessful) {
                        Log.d("IMAGE SUCCESS", responseUpload.body()?.string().orEmpty())
                    }
                }
            } catch (e: HttpException) {
                Log.d("IMAGE UPLOAD", "HTTP error: ${e.response()?.errorBody()?.string()}", e)
            } catch (e: Exception) {
                Log.d("IMAGE UPLOAD", "Upload failed", e)
            } finally {
                imagePreviewContainer.removeAllViews()
                currentMaxImage = 0
                getImages(petProductId)
            }
        }
    }

    fun getImages(petProductId: Int) {
        lifecycleScope.launch {
            try {
                val response = apiCall.getPetProductImage(petProductId)
                if (response.isSuccessful) {
                    val imageList = response.body().orEmpty()
                    if (imageList.isEmpty()) return@launch

                    imageList.forEach { imageItem ->
                        val bytes = Base64.decode(imageItem.imageData, Base64.DEFAULT)
                        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

                        val imageView = ImageView(this@UpdatePetProductActivity)
                        imageView.layoutParams = LinearLayout.LayoutParams(
                            (180 * resources.displayMetrics.density).toInt(),
                            (180 * resources.displayMetrics.density).toInt()
                        )
                        imageView.setBackgroundColor("#EEEEEE".toColorInt())
                        imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                        imageView.contentDescription = "Product photo preview"
                        imageView.setImageBitmap(bitmap)
                        imageView.setOnClickListener {
                            deleteImage(petProductId, imageItem.id)
                            imagePreviewContainer.removeView(imageView)
                            currentMaxImage -= 1
                        }

                        imagePreviewContainer.addView(imageView)
                        currentMaxImage += 1
                    }
                }
            } catch (e: HttpException) {
                Log.d("IMAGES", "HTTP error", e)
            } catch (e: Exception) {
                Log.d("IMAGES", "Load error", e)
            }
        }
    }

    fun deleteImage(petProductId: Int, petProductImgId: Int) {
        lifecycleScope.launch {
            try {
                val response = apiCall.deletePetProductImage(petProductId, petProductImgId)
                if (response.isSuccessful) {
                    Log.d("IMAGEDELETE", "Deleted $petProductImgId")
                } else {
                    Log.d("IMAGEDELETE", "Failed ${response.code()}")
                }
            } catch (e: HttpException) {
                Log.d("IMAGEDELETE", "DELETED", e)
            } catch (e: Exception) {
                Log.d("IMAGEDELETE", "DELETED", e)
            }
        }
    }

    fun updatePetProduct(petProductId: Int, updatePetProduct: PetProduct) {
        lifecycleScope.launch {
            try {
                val response = apiCall.sellerUpdatePetProduct(petProductId, updatePetProduct)
                if (response.isSuccessful) {
                    loadPetProduct(petProductId)
                }
            } catch (e: HttpException) {
                Log.d("PETPRODUCT", "Update HTTP error", e)
            } catch (e: Exception) {
                Log.d("PETPRODUCT", "Update error", e)
            }
        }
    }

    fun deleteOnePetProduct() {
        lifecycleScope.launch {
            try {
                val petProductId = intent.getIntExtra("petProductId", 0)
                val response = apiCall.deleteOnePetProduct(petProductId)
                if (response.isSuccessful) {
                    finish()
                }
            } catch (e: HttpException) {
                Log.d("PETPRODUCT", "Update HTTP error", e)
            } catch (e: Exception) {
                Log.d("PETPRODUCT", "Update error", e)
            }
        }
    }

    fun dropDownSetup() {
        dropdownPetSupplyType.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, supplyTypes)
        )
    }
}