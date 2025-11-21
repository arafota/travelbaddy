package com.example.travelbuddy

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.travelbuddy.data.LocalDataSource
import com.example.travelbuddy.util.IntentUtil
import com.example.travelbuddy.util.MapUtil
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.squareup.picasso.Picasso

class CityDetailActivity : AppCompatActivity(), OnMapReadyCallback {
    
    private lateinit var titleTextView: TextView
    private lateinit var descriptionTextView: TextView
    private lateinit var cityImageView: ImageView
    private var cityId: Int = 0
    private var userId: Int = 0
    private var isFavorite: Boolean = false
    private var cityName: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_city_detail)
        
        // Configuration de la barre d'action
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        // Récupération de l'ID utilisateur depuis les préférences
        userId = getSharedPreferences("user_prefs", MODE_PRIVATE)
            .getInt("user_id", 0)
        
        // Initialisation des vues
        titleTextView = findViewById(R.id.cityTitleTextView)
        descriptionTextView = findViewById(R.id.cityDescriptionTextView)
        cityImageView = findViewById(R.id.cityImageView)
        
        // Récupération de l'ID de la ville
        cityId = intent.getIntExtra("CITY_ID", 0)
        
        if (cityId == 0) {
            Toast.makeText(this, R.string.error_city_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        // Chargement des données de la ville
        loadCityData()
        
        // Vérifier si la ville est dans les favoris
        checkIfFavorite()
        
        // Initialisation de la carte
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }
    
    private fun loadCityData() {
        val city = LocalDataSource.getCityById(cityId)
        
        if (city == null) {
            Toast.makeText(this, R.string.error_city_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        // Sauvegarde du nom de la ville
        cityName = city.name
        
        // Mise à jour du titre de l'activité
        title = "${city.name}, ${city.country}"
        
        // Mise à jour des vues
        titleTextView.text = "${city.name}, ${city.country}"
        descriptionTextView.text = city.description
        
        // Chargement de l'image
        Picasso.get()
            .load(city.imageUrl)
            .placeholder(R.drawable.placeholder_image)
            .error(R.drawable.error_image)
            .into(cityImageView)
    }
    
    private fun checkIfFavorite() {
        if (userId == 0) return
        
        val favorites = LocalDataSource.getFavorites(userId)
        isFavorite = favorites.any { it.id == cityId }
        invalidateOptionsMenu() // Mettre à jour le menu avec l'état du favori
    }
    
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.city_detail_menu, menu)
        
        // Mettre à jour l'icône du favori en fonction de l'état
        val favoriteItem = menu.findItem(R.id.action_favorite)
        if (isFavorite) {
            favoriteItem.setIcon(R.drawable.ic_favorite)
            favoriteItem.setTitle(R.string.remove_from_favorites)
        } else {
            favoriteItem.setIcon(R.drawable.ic_favorite_border)
            favoriteItem.setTitle(R.string.add_to_favorites)
        }
        
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                // Gérer le bouton de retour
                finish()
                true
            }
            R.id.action_favorite -> {
                toggleFavorite()
                true
            }
            R.id.action_journal -> {
                openJournal()
                true
            }
            R.id.action_contacts -> {
                openContacts()
                true
            }
            R.id.action_search -> {
                searchCity()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun toggleFavorite() {
        if (userId == 0) {
            Toast.makeText(this, R.string.error_login_required, Toast.LENGTH_SHORT).show()
            return
        }
        
        val result = if (isFavorite) {
            LocalDataSource.removeFavorite(userId, cityId)
        } else {
            LocalDataSource.addFavorite(userId, cityId)
        }
        
        if (result) {
            isFavorite = !isFavorite
            invalidateOptionsMenu()
            
            val message = if (isFavorite) {
                R.string.added_to_favorites
            } else {
                R.string.removed_from_favorites
            }
            
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun openJournal() {
        if (userId == 0) {
            Toast.makeText(this, R.string.error_login_required, Toast.LENGTH_SHORT).show()
            return
        }
        
        val intent = Intent(this, JournalActivity::class.java).apply {
            putExtra("CITY_ID", cityId)
            putExtra("CITY_NAME", cityName)
        }
        startActivity(intent)
    }
    
    private fun openContacts() {
        val intent = Intent(this, ContactsActivity::class.java).apply {
            putExtra("CITY_ID", cityId)
            putExtra("CITY_NAME", cityName)
        }
        startActivity(intent)
    }
    
    private fun searchCity() {
        val intent = IntentUtil.createSearchIntent(cityName)
        startActivity(intent)
    }
    
    override fun onMapReady(googleMap: GoogleMap) {
        // Configuration de la carte avec les données de la ville
        MapUtil.setupMap(googleMap, cityId)
    }
} 