package com.example.travelbuddy

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.travelbuddy.data.LocalDataSource
import com.example.travelbuddy.model.Contact
import com.example.travelbuddy.util.IntentUtil
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ContactsActivity : AppCompatActivity() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: View
    private lateinit var adapter: ContactAdapter
    private var cityId: Int = 0
    private var cityName: String = ""
    
    companion object {
        private const val PERMISSION_CALL_PHONE = 101
        private const val PERMISSION_SEND_SMS = 102
        private const val ADD_CONTACT_REQUEST = 201
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacts)
        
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
        title = "$cityName: ${getString(R.string.contacts)}"
        
        // Initialisation des vues
        recyclerView = findViewById(R.id.contactsRecyclerView)
        emptyView = findViewById(R.id.emptyView)
        
        // Configuration du RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ContactAdapter(
            onCallClick = { contact -> initiateCall(contact) },
            onSmsClick = { contact -> initiateSms(contact) },
            onLongClick = { contact -> confirmDelete(contact) }
        )
        recyclerView.adapter = adapter
        
        // Configuration du bouton d'ajout
        val fabAddContact: FloatingActionButton = findViewById(R.id.fabAddContact)
        fabAddContact.setOnClickListener {
            val intent = Intent(this, AddContactActivity::class.java).apply {
                putExtra("CITY_ID", cityId)
                putExtra("CITY_NAME", cityName)
            }
            startActivityForResult(intent, ADD_CONTACT_REQUEST)
        }
        
        // Chargement des contacts
        loadContacts()
    }
    
    private fun loadContacts() {
        val contacts = LocalDataSource.getContactsForCity(cityId)
        adapter.submitList(contacts)
        
        if (contacts.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }
    
    private fun initiateCall(contact: Contact) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), PERMISSION_CALL_PHONE)
            return
        }
        
        val intent = IntentUtil.createCallIntent(contact.phoneNumber)
        startActivity(intent)
    }
    
    private fun initiateSms(contact: Contact) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.SEND_SMS), PERMISSION_SEND_SMS)
            return
        }
        
        val intent = IntentUtil.createSmsIntent(contact.phoneNumber)
        startActivity(intent)
    }
    
    private fun confirmDelete(contact: Contact) {
        AlertDialog.Builder(this)
            .setTitle(contact.name)
            .setMessage(R.string.contact_delete_confirm)
            .setPositiveButton(R.string.yes) { _, _ ->
                deleteContact(contact)
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }
    
    private fun deleteContact(contact: Contact) {
        if (LocalDataSource.deleteContact(contact.id)) {
            loadContacts()
        }
    }
    
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        when (requestCode) {
            PERMISSION_CALL_PHONE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission accordée, mais nous ne pouvons pas rappeler la méthode précédente
                    // car nous ne savons pas quel contact était concerné
                    Toast.makeText(this, R.string.call, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, R.string.error_phone_permission, Toast.LENGTH_SHORT).show()
                }
            }
            PERMISSION_SEND_SMS -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, R.string.send_sms, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, R.string.error_sms_permission, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == ADD_CONTACT_REQUEST && resultCode == RESULT_OK) {
            loadContacts()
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