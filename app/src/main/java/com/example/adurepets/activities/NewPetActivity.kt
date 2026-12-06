package com.example.adurepets.activities

import android.app.DatePickerDialog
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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.adurepets.ApiService
import com.example.adurepets.R
import com.example.adurepets.RetrofitInstance
import com.example.adurepets.enums.AnimalType
import com.example.adurepets.enums.Gender
import com.example.adurepets.enums.ListingType
import com.example.adurepets.models.Pet
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.time.LocalDate
import java.util.Calendar
import androidx.core.graphics.toColorInt
import androidx.core.view.forEach
import com.github.penfeizhou.animation.apng.APNGDrawable
import com.github.penfeizhou.animation.loader.ResourceStreamLoader
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody.Part
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.FileDescriptor
import java.net.URI

class NewPetActivity : AppCompatActivity() {

    private lateinit var api: ApiService
    private lateinit var imagePreviewContainer: LinearLayout
    private var listOfUri = mutableListOf<Uri>()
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

    private var onCreateLoading = false

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_new_pet)
        window.statusBarColor = "#4C9A92".toColorInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainScrollable)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            WindowInsetsCompat.CONSUMED
        }
        api = RetrofitInstance.getApi(this)
        imagePreviewContainer = findViewById(R.id.imagePreviewContainer)

        val petName: TextInputEditText = findViewById(R.id.petName)
        val petBirth: TextInputEditText = findViewById(R.id.petBirth)
        val dropdownListTYpe: AutoCompleteTextView = findViewById(R.id.dropdownListType)
        val petPrice: TextInputEditText = findViewById(R.id.petPrice)
        val dropdownGender: AutoCompleteTextView =  findViewById(R.id.dropdownGender)
        val petDescription: TextInputEditText = findViewById(R.id.petDescription)
        val dropdownAnimalType: AutoCompleteTextView = findViewById(R.id.dropdownAnimalType)
        val petBreed: TextInputEditText = findViewById(R.id.petBreed)
        val petAvailable: CheckBox = findViewById(R.id.petAvailable)
        val photoPickerBtn: MaterialButton = findViewById(R.id.photoPickerBtn)

        val addPetBtn: MaterialButton = findViewById(R.id.addPetBtn)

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
            if (onCreateLoading) return@setOnClickListener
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
                try {
                    onCreateLoading = true
                    addPetBtn.text = ""
                    val isSuccess = api.newPet(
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
                    if (isSuccess.isSuccessful) {
                        var hasImage = false
                        imagePreviewContainer.forEach { view ->
                            if (view is ImageView) {
                                hasImage = true
                                return@forEach
                            }
                        }
                        if (hasImage) {
                            var parcelFileDescriptor : ParcelFileDescriptor? = null
                            var fileDescriptor: FileDescriptor? = null
                            var image: Bitmap? = null
                            var bytesImageEncoded: ByteArray? = null
                            var imageBytes: RequestBody? = null
                            val imageFormsData = mutableListOf<Part>()

                                for (uri in listOfUri) {
                                    val byteArrayOutputStream = ByteArrayOutputStream()
                                    parcelFileDescriptor = this@NewPetActivity.contentResolver.openFileDescriptor(uri, "r")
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

                            val responseUpload = api.uploadFile(
                                isSuccess.body()!!.string().toInt(),
                                imageFormsData
                            )
                            if (responseUpload.isSuccessful) {
                                Log.d("IMAGE SUCCESS", responseUpload.body()!!.string())
                            }
                        }
                        Log.d("Creation", "Done ${isSuccess.body()!!.string()}")
                    }
                } catch (e: HttpException) {
                    Log.d("Creation", "Failed ${e.response()?.errorBody()?.string()}")
                } catch (e: Exception) {
                    Log.d("Creation", "Failed", e)
                } finally {
                    onCreateLoading = false
                    addPetBtn.text = "Add Pet"
                    resetPetFields(
                        petName,
                        petBirth,
                        dropdownListTYpe,
                        petPrice,
                        dropdownGender,
                        petDescription,
                        dropdownAnimalType,
                        petBreed,
                        petAvailable
                    )
                }
            }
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

    private fun resetPetFields(
        petName: TextInputEditText,
        petBirth: TextInputEditText,
        dropdownListType: AutoCompleteTextView,
        petPrice: TextInputEditText,
        dropdownGender: AutoCompleteTextView,
        petDescription: TextInputEditText,
        dropdownAnimalType: AutoCompleteTextView,
        petBreed: TextInputEditText,
        petAvailable: CheckBox
    ) {
        petName.text?.clear()
        petBirth.text?.clear()
        dropdownListType.text.clear()
        petPrice.text?.clear()
        dropdownGender.text.clear()
        petDescription.text?.clear()
        dropdownAnimalType.text.clear()
        petBreed.text?.clear()
        petAvailable.isChecked = true
    }
}