package com.example.travelbuddy

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddJournalEntryActivity : AppCompatActivity() {
    private lateinit var photoPreview: ImageView
    private lateinit var captionEdit: TextInputEditText
    private var currentPhotoPath: String? = null
    private lateinit var dbHelper: DatabaseHelper

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            currentPhotoPath?.let { path ->
                photoPreview.setImageURI(Uri.parse(path))
            }
        }
    }

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val selectedImage = result.data?.data
            selectedImage?.let {
                photoPreview.setImageURI(it)
                currentPhotoPath = it.toString()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_journal_entry)

        // Configuration de la toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Initialisation des vues
        photoPreview = findViewById(R.id.photo_preview)
        captionEdit = findViewById(R.id.edit_caption)
        val takePhotoButton = findViewById<MaterialButton>(R.id.btn_take_photo)
        val choosePhotoButton = findViewById<MaterialButton>(R.id.btn_choose_photo)
        val saveButton = findViewById<FloatingActionButton>(R.id.fab_save)

        // Initialisation de la base de données
        dbHelper = DatabaseHelper(this)

        // Configuration des boutons
        takePhotoButton.setOnClickListener { checkCameraPermissionAndTakePhoto() }
        choosePhotoButton.setOnClickListener { pickImageFromGallery() }
        saveButton.setOnClickListener { saveJournalEntry() }
    }

    private fun checkCameraPermissionAndTakePhoto() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                takePhoto()
            }
            else -> {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA),
                    CAMERA_PERMISSION_REQUEST_CODE
                )
            }
        }
    }

    private fun takePhoto() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (takePictureIntent.resolveActivity(packageManager) != null) {
            try {
                val photoFile = createImageFile()
                photoFile?.let {
                    val photoURI = FileProvider.getUriForFile(
                        this,
                        "com.example.travelbuddy.fileprovider",
                        it
                    )
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                    takePictureLauncher.launch(takePictureIntent)
                }
            } catch (ex: IOException) {
                Toast.makeText(this, R.string.error_saving_photo, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun pickImageFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImageLauncher.launch(intent)
    }

    @Throws(IOException::class)
    private fun createImageFile(): File? {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "JPEG_${timeStamp}_"
        val storageDir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES)
        return File.createTempFile(
            imageFileName,
            ".jpg",
            storageDir
        ).apply {
            currentPhotoPath = absolutePath
        }
    }

    private fun saveJournalEntry() {
        if (currentPhotoPath == null) {
            Toast.makeText(this, R.string.error_no_photo, Toast.LENGTH_SHORT).show()
            return
        }

        val caption = captionEdit.text?.toString()?.trim() ?: ""
        val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("image_path", currentPhotoPath)
            put("caption", caption)
            put("date", date)
        }

        val newRowId = db.insert("journal_entries", null, values)
        if (newRowId != -1L) {
            Toast.makeText(this, R.string.journal_entry_added, Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, R.string.error_saving_photo, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100
    }
} 