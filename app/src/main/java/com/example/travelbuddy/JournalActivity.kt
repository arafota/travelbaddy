package com.example.travelbuddy

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.widget.Toolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.widget.ImageView
import com.bumptech.glide.Glide

class JournalActivity : AppCompatActivity() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var adapter: JournalAdapter
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var database: SQLiteDatabase
    
    private var cityId: Int = 0
    private var cityName: String = ""
    private var userId: Int = 0
    
    companion object {
        private const val PERMISSION_CAMERA = 101
        private const val PERMISSION_STORAGE = 102
        private const val ADD_PHOTO_REQUEST = 201
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_journal)
        
        // Configuration de la toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        // Récupération des données de l'intent
        cityId = intent.getIntExtra("CITY_ID", 0)
        cityName = intent.getStringExtra("CITY_NAME") ?: ""
        
        // Récupération de l'ID utilisateur depuis les préférences
        userId = getSharedPreferences("user_prefs", MODE_PRIVATE)
            .getInt("user_id", 0)
        
        if (cityId == 0 || userId == 0) {
            Toast.makeText(this, R.string.error_city_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        // Définition du titre de l'activité
        title = "$cityName: ${getString(R.string.journal)}"
        
        // Initialisation des vues
        recyclerView = findViewById(R.id.journal_recycler_view)
        emptyView = findViewById(R.id.empty_view)
        val fab = findViewById<FloatingActionButton>(R.id.fab_add_journal_entry)
        
        // Configuration du RecyclerView
        recyclerView.layoutManager = GridLayoutManager(this, 2)
        adapter = JournalAdapter(
            emptyList(),
            onEntryClick = { entry ->
                // Afficher les détails de l'entrée
                showJournalEntryDetails(entry)
            },
            onEntryLongClick = { entry ->
                // Afficher le menu contextuel pour supprimer l'entrée
                confirmDeleteEntry(entry.id.toInt())
            }
        )
        recyclerView.adapter = adapter
        
        // Initialisation de la base de données
        dbHelper = DatabaseHelper(this)
        database = dbHelper.readableDatabase
        
        // Chargement des entrées du journal
        loadJournalEntries()
        
        // Configuration du FAB
        fab.setOnClickListener {
            startActivity(Intent(this, AddJournalEntryActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadJournalEntries()
    }

    private fun loadJournalEntries() {
        val entries = mutableListOf<JournalEntry>()
        val cursor = database.query(
            "journal_entries",
            null,
            null,
            null,
            null,
            null,
            "date DESC"
        )

        cursor?.use {
            if (it.moveToFirst()) {
                do {
                    val entry = JournalEntry(
                        id = it.getLong(it.getColumnIndexOrThrow("id")),
                        imagePath = it.getString(it.getColumnIndexOrThrow("image_path")),
                        caption = it.getString(it.getColumnIndexOrThrow("caption")),
                        date = it.getString(it.getColumnIndexOrThrow("date"))
                    )
                    entries.add(entry)
                } while (it.moveToNext())
            }
        }

        adapter.updateEntries(entries)
        updateEmptyView()
    }

    private fun updateEmptyView() {
        if (adapter.itemCount == 0) {
            recyclerView.visibility = View.GONE
            emptyView.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            emptyView.visibility = View.GONE
        }
    }

    private fun showPhotoOptions() {
        val options = arrayOf(getString(R.string.take_photo), getString(R.string.choose_from_gallery))
        
        AlertDialog.Builder(this)
            .setTitle(R.string.add_photo)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermission()
                    1 -> checkStoragePermission()
                }
            }
            .show()
    }
    
    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), PERMISSION_CAMERA)
            return
        }
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), PERMISSION_STORAGE)
            return
        }
        
        openCamera()
    }
    
    private fun checkStoragePermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), PERMISSION_STORAGE)
            return
        }
        
        openGallery()
    }
    
    private fun openCamera() {
        val intent = Intent(this, AddJournalEntryActivity::class.java).apply {
            putExtra("CITY_ID", cityId)
            putExtra("CITY_NAME", cityName)
            putExtra("USER_ID", userId)
            putExtra("SOURCE", "CAMERA")
        }
        startActivityForResult(intent, ADD_PHOTO_REQUEST)
    }

    private fun openGallery() {
        val intent = Intent(this, AddJournalEntryActivity::class.java).apply {
            putExtra("CITY_ID", cityId)
            putExtra("CITY_NAME", cityName)
            putExtra("USER_ID", userId)
            putExtra("SOURCE", "GALLERY")
        }
        startActivityForResult(intent, ADD_PHOTO_REQUEST)
    }
    
    private fun confirmDeleteEntry(entryId: Int) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setMessage(R.string.journal_entry_delete_confirm)
            .setPositiveButton(R.string.yes) { _, _ ->
                deleteJournalEntry(entryId)
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }
    
    private fun deleteJournalEntry(entryId: Int) {
        if (LocalDataSource.deleteJournalEntry(entryId)) {
            loadJournalEntries()
        }
    }
    
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        when (requestCode) {
            PERMISSION_CAMERA -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    checkStoragePermission()
                } else {
                    Toast.makeText(this, R.string.error_camera_permission, Toast.LENGTH_SHORT).show()
                }
            }
            PERMISSION_STORAGE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    if (permissions[0] == Manifest.permission.WRITE_EXTERNAL_STORAGE) {
                        openCamera()
                    } else {
                        openGallery()
                    }
                } else {
                    Toast.makeText(this, R.string.error_storage_permission, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == ADD_PHOTO_REQUEST && resultCode == Activity.RESULT_OK) {
            loadJournalEntries()
        }
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        database.close()
        dbHelper.close()
    }

    private fun showJournalEntryDetails(entry: JournalEntry) {
        // Créer une boîte de dialogue pour afficher les détails de l'entrée
        val dialogView = layoutInflater.inflate(R.layout.dialog_journal_entry_details, null)
        val imageView = dialogView.findViewById<ImageView>(R.id.detail_image)
        val captionView = dialogView.findViewById<TextView>(R.id.detail_caption)
        val dateView = dialogView.findViewById<TextView>(R.id.detail_date)
        
        // Remplir les détails
        Glide.with(this)
            .load(entry.imagePath)
            .into(imageView)
        
        captionView.text = entry.caption
        dateView.text = entry.date
        
        // Afficher la boîte de dialogue
        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton(R.string.close, null)
            .create()
            .show()
    }
} 