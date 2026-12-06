package com.example.adurepets.activities

import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.forEach
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.PagerSnapHelper
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.adapters.PetImageListAdapter
import com.example.adurepets.enums.AnimalType
import com.example.adurepets.enums.Gender
import com.example.adurepets.enums.ListingType
import com.example.adurepets.models.Pet
import com.example.adurepets.models.PetImage
import com.github.penfeizhou.animation.apng.APNGDrawable
import com.github.penfeizhou.animation.loader.ResourceStreamLoader
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.FileDescriptor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Base64
import java.util.Calendar

@RequiresApi(Build.VERSION_CODES.O)
class UpdatePetActivity : AppCompatActivity() {

    private lateinit var api: ApiService
    private lateinit var imagePreviewContainer: LinearLayout
    private lateinit var imageLoadingPreview: ImageView
    private var listOfUri = mutableListOf<Uri>()
    private var listOfBitMap = mutableListOf<Bitmap>()
    private var currentMaxItem = 3
    private var currentMaxImage = 0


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

    private var onUpdatingLoading = false
    private var onGettingImages = false

    private lateinit var petName: TextInputEditText
    private lateinit var petBirth: TextInputEditText
    private lateinit var dropdownListTYpe: AutoCompleteTextView
    private lateinit var petPrice: TextInputEditText
    private lateinit var dropdownGender: AutoCompleteTextView
    private lateinit var petDescription: TextInputEditText
    private lateinit var dropdownAnimalType: AutoCompleteTextView
    private lateinit var petBreed: TextInputEditText
    private lateinit var petAvailable: CheckBox
    private lateinit var photoPickerBtn: MaterialButton
    private lateinit var addPetBtn: MaterialButton

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_update_pet)
        window.statusBarColor = "#4C9A92".toColorInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainScrollable)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            WindowInsetsCompat.CONSUMED
        }

        api = RetrofitInstance.getApi(this)
        imagePreviewContainer = findViewById(R.id.imagePreviewContainer)
        imageLoadingPreview = findViewById(R.id.imageLoadingPreview)
        val creationLoadingImg: ImageView = findViewById(R.id.updatingLoadingImg)
        val loadingAPNGDrawable = APNGDrawable(ResourceStreamLoader(
            this,
            R.drawable.icons8_loading_50_apng
        ))
        val loadingImgApngDrawable = APNGDrawable(ResourceStreamLoader(
            this,
            R.drawable.icons8_loading_48_apng
        ))
        creationLoadingImg.setImageDrawable(loadingAPNGDrawable)
        loadingAPNGDrawable.start()
        imageLoadingPreview.setImageDrawable(loadingImgApngDrawable)
        loadingAPNGDrawable.start()

        val petId = intent.getIntExtra("petId", 0)

        petName = findViewById(R.id.petName)
        petBirth = findViewById(R.id.petBirth)
        dropdownListTYpe = findViewById(R.id.dropdownListType)
        petPrice = findViewById(R.id.petPrice)
        dropdownGender = findViewById(R.id.dropdownGender)
        petDescription = findViewById(R.id.petDescription)
        dropdownAnimalType = findViewById(R.id.dropdownAnimalType)
        petBreed = findViewById(R.id.petBreed)
        petAvailable = findViewById(R.id.petAvailable)
        photoPickerBtn = findViewById(R.id.photoPickerBtn)
        addPetBtn = findViewById(R.id.updatePetBtn)

        val listTypes = listOf(ListingType.FOR_ADOPTION, ListingType.FOR_SALE)
        val genders = listOf(Gender.FEMALE, Gender.MALE)
        val animalTypes = listOf(AnimalType.CAT, AnimalType.AQUATIC, AnimalType.DOG, AnimalType.OTHER,
            AnimalType.RODENT, AnimalType.BIRD, AnimalType.REPTILE)
        val adapterListType = ArrayAdapter(this, R.layout.item_fragment_dropdown, listTypes)
        val adapterGender = ArrayAdapter(this, R.layout.item_fragment_dropdown, genders)
        val adapterAnimalType = ArrayAdapter(this, R.layout.item_fragment_dropdown, animalTypes)

        dropdownListTYpe.setAdapter(adapterListType)
        dropdownGender.setAdapter(adapterGender)
        dropdownAnimalType.setAdapter(adapterAnimalType)

        update(petId)
        getImages(petId)

        petBirth.setOnClickListener {
            val calendar = Calendar.getInstance()

            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(
                this,
                { _, selectedYear, selectedMonth, selectedDay ->

                    val selectedDate = String.format(
                        "%04d-%02d-%02d",
                        selectedYear,
                        selectedMonth + 1,
                        selectedDay
                    )

                    petBirth.setText(selectedDate)
                },
                year,
                month,
                day
            )

            datePicker.datePicker.maxDate = System.currentTimeMillis()

            datePicker.show()
        }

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

        addPetBtn.setOnClickListener {
            if (onUpdatingLoading) return@setOnClickListener
            val name = petName.text.toString().trim()
            val birth = petBirth.text.toString().trim()
            val listType = dropdownListTYpe.text.toString().trim()
            val price = petPrice.text.toString().trim()
            val gender = dropdownGender.text.toString().trim()
            val description = petDescription.text.toString().trim()
            val animalType = dropdownAnimalType.text.toString().trim()
            val breed = petBreed.text.toString().trim()
            val available = petAvailable.isChecked

            var valid = true

            // Pet name
            if (name.isBlank()) {
                petName.error = "Pet name is required"
                valid = false
            }

            // Date of birth
            if (birth.isBlank()) {
                petBirth.error = "Date of birth is required"
                valid = false
            }

            // Listing type
            if (listType.isBlank()) {
                dropdownListTYpe.error = "Please select a listing type"
                valid = false
            }

            // Price
            if (price.isBlank()) {
                petPrice.error = "Price is required"
                valid = false
            } else {
                val priceValue = price.toDoubleOrNull()

                if (priceValue == null || priceValue < 0) {
                    petPrice.error = "Please enter a valid price"
                    valid = false
                }
            }

            // Gender
            if (gender.isBlank()) {
                dropdownGender.error = "Please select a gender"
                valid = false
            }

            // Description
            if (description.isBlank()) {
                petDescription.error = "Description is required"
                valid = false
            }

            // Animal type
            if (animalType.isBlank()) {
                dropdownAnimalType.error = "Please select an animal type"
                valid = false
            }

            // Breed
            if (breed.isBlank()) {
                petBreed.error = "Breed is required"
                valid = false
            }

            // Don't continue if validation failed
            if (!valid) {
                return@setOnClickListener
            }
            lifecycleScope.launch {
                if (petId == 0) return@launch
                try {
                    onUpdatingLoading = true
                    creationLoadingImg.visibility = View.VISIBLE
                    addPetBtn.text = ""
                    val isSuccess = api.updatePet(
                        petId,
                        Pet(
                            id = null,
                            name,
                            LocalDate.parse(birth).toString(),
                            ListingType.valueOf(listType),
                            price.toDouble(),
                            Gender.valueOf(gender),
                            description,
                            AnimalType.valueOf(animalType),
                            breed,
                            available
                        )
                    )
                    Log.d("CHECKINGING", isSuccess.toString())
                } catch (e: HttpException) {
                    Log.d("Creation", "Failed ${e.response()?.errorBody()?.string()}")
                } catch (e: Exception) {
                    Log.d("Creation", "Failed", e)
                } finally {
                    onUpdatingLoading = false
                    creationLoadingImg.visibility = View.GONE
                    addPetBtn.text = "Update Pet"
                }
            }
        }

        findViewById<MaterialButton>(R.id.removePetBtn).setOnClickListener {
            deletePet()
        }
    }

    private fun deletePet() {
        lifecycleScope.launch {
            val petId = intent.getIntExtra("petId", 0)
            try {
                val response = api.deletePet(petId)
                if (response.isSuccessful) {
                    finish()
                }
            } catch (e: HttpException) {

            } catch (e: Exception) {

            }
        }
    }

    fun uploadImg(uris: List<Uri>) {
        if (uris.isEmpty()) return

        lifecycleScope.launch {
            val petId = intent.getIntExtra("petId", 0)
            if (petId == 0) return@launch

            try {
                imageLoadingPreview.visibility = View.VISIBLE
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
                    val responseUpload = api.uploadFile(petId, imageFormsData)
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
                listOfBitMap.clear()
                currentMaxImage = 0
                getImages(petId)
            }
        }
    }

    fun getImages(petId: Int) {
        var imageList: List<PetImage>
        lifecycleScope.launch {
            try {
                imageLoadingPreview.visibility = View.VISIBLE
                val response = api.getImagePet(petId)
                if (response.isSuccessful) {
                    imageList = response.body()!!
                    if (imageList.isEmpty()) return@launch
                    imageList.forEach { imageItem ->
                        val bytesImageDecoded: ByteArray? = Base64.getDecoder().decode(imageItem.imageData)
                        val byteArrayInputStream = ByteArrayInputStream(bytesImageDecoded)
                        val bitmap = BitmapFactory.decodeStream(byteArrayInputStream)

                        val imageView = ImageView(this@UpdatePetActivity)
                        imageView.layoutParams = LinearLayout.LayoutParams(
                            (180 * resources.displayMetrics.density).toInt(),
                            (180 * resources.displayMetrics.density).toInt()
                        )
                        imageView.setBackgroundColor("#EEEEEE".toColorInt())
                        imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                        imageView.contentDescription = "Pet photo preview"
                        imageView.setImageBitmap(bitmap)
                        imageView.setOnClickListener {
                            deleteImage(imageItem.petId, imageItem.id)
                            imagePreviewContainer.removeView(imageView)
                            listOfBitMap.remove(bitmap)
                            currentMaxImage -= 1
                        }

                        listOfBitMap.add(bitmap)
                        imagePreviewContainer.addView(imageView)
                        currentMaxImage += 1
                    }
                }
            } catch (e: HttpException) {
                Log.d("IMAGEEEEE", "something", e)
            } catch (e: Exception) {
                Log.d("IMAGEEEEE", "something", e)
            } finally {
                imageLoadingPreview.visibility = View.GONE
                imagePreviewContainer.visibility = View.VISIBLE
            }
        }
    }
    fun deleteImage(petId: Int, petImgId: Int) {
        lifecycleScope.launch {
            try {
                val response = api.deletePetImage(petId, petImgId)

                if (response.isSuccessful) {
                    Log.d("IMAGEDELETE", response.body()!!.string())
                }
            } catch (e: HttpException) {
                Log.d("IMAGEDELETE", "DELETED", e)
            } catch (e: Exception) {
                Log.d("IMAGEDELETE", "DELETED", e)
            }
        }
    }

    fun update(petId: Int) {
        lifecycleScope.launch {
            try {
                val petInfo: Pet
                val response = api.getOneSellerPet(petId)
                if (response.isSuccessful) {
                    petInfo = response.body()!!

                    petInfo.let {
                        petName.setText(it.name)
                        petBirth.setText(it.dateOfBirth)
                        petBreed.setText(it.breed)
                        petPrice.setText("%.2f".format(it.price))
                        petDescription.setText(it.description)
                        petAvailable.isChecked = it.available
                        dropdownListTYpe.setText(it.listType.toString(), false)
                        dropdownGender.setText(it.gender.toString(), false)
                        dropdownAnimalType.setText(it.animalType.toString(), false)
                    }

                    Log.d("PETDETAIL", response.toString())

                }
            } catch (e: HttpException) {

                Log.d("PETDETAIL", "Something Happen At ${e.response()}")
            } catch (e: Exception) {
                Log.d("PETDETAIL", "Something Happen ", e)
            }
        }
    }
}