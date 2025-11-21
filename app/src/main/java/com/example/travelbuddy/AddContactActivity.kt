package com.example.travelbuddy

import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.travelbuddy.data.LocalDataSource
import com.example.travelbuddy.model.Contact
import com.google.android.material.textfield.TextInputEditText

class AddContactActivity : AppCompatActivity() {
    
    private lateinit var nameEditText: TextInputEditText
    private lateinit var phoneEditText: TextInputEditText
    private lateinit var noteEditText: TextInputEditText
    private lateinit var saveButton: Button
    
    private var cityId: Int = 0
    private var cityName: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_contact)
        
        // Configuration de la barre d'action
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        // Récupération des données de l'intent
        cityId = intent.getIntExtra("CITY_ID", 0)
        cityName = intent.getStringExtra("CITY_NAME") ?: ""
        
        if (cityId == 0) {
            Toast.makeText(this, R.string.error_city_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        // Définition du titre de l'activité
        title = getString(R.string.add_contact)
        
        // Initialisation des vues
        nameEditText = findViewById(R.id.contactNameEditText)
        phoneEditText = findViewById(R.id.contactPhoneEditText)
        noteEditText = findViewById(R.id.contactNoteEditText)
        saveButton = findViewById(R.id.saveButton)
        
        // Configuration du bouton de sauvegarde
        saveButton.setOnClickListener {
            saveContact()
        }
    }
    
    private fun saveContact() {
        val name = nameEditText.text.toString().trim()
        val phone = phoneEditText.text.toString().trim()
        val note = noteEditText.text.toString().trim()
        
        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, R.string.error_fields_required, Toast.LENGTH_SHORT).show()
            return
        }
        
        val contact = Contact(
            cityId = cityId,
            name = name,
            phoneNumber = phone,
            note = note
        )
        
        val result = LocalDataSource.addContact(contact)
        
        if (result != null) {
            Toast.makeText(this, R.string.contact_added, Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finish()
        } else {
            Toast.makeText(this, R.string.error_network, Toast.LENGTH_SHORT).show()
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
} 