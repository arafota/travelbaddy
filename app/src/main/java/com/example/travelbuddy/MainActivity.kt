package com.example.travelbuddy

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.navigation.NavigationView
import com.example.travelbuddy.data.LocalDataSource
import com.example.travelbuddy.model.City

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {
    
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var toolbar: Toolbar
    private lateinit var navView: NavigationView
    private lateinit var adapter: CityAdapter
    private var userId: Int = 0
    private var currentlyShowingFavorites = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        
        drawerLayout = findViewById(R.id.drawer_layout)
        navView = findViewById(R.id.nav_view)
        recyclerView = findViewById(R.id.recyclerView)
        
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar, 
            R.string.navigation_drawer_open, 
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        
        navView.setNavigationItemSelectedListener(this)
        
        // Récupération de l'ID utilisateur depuis les préférences
        userId = getSharedPreferences("user_prefs", MODE_PRIVATE)
            .getInt("user_id", 0)
        
        setupRecyclerView()
        loadCities()
    }
    
    override fun onResume() {
        super.onResume()
        // Actualiser les données lorsqu'on revient sur l'activité
        if (currentlyShowingFavorites) {
            loadFavorites()
        } else {
            loadCities()
        }
    }
    
    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = CityAdapter(
            emptyList(),
            onItemClick = { city ->
                val intent = Intent(this@MainActivity, CityDetailActivity::class.java)
                intent.putExtra("CITY_ID", city.id)
                startActivity(intent)
            },
            onFavoriteClick = { city, isFavorite ->
                val message = if (isFavorite) {
                    getString(R.string.added_to_favorites)
                } else {
                    getString(R.string.removed_from_favorites)
                }
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                
                // Si on est sur la page des favoris, actualiser la liste
                if (currentlyShowingFavorites && !isFavorite) {
                    loadFavorites()
                }
            }
        )
        recyclerView.adapter = adapter
    }
    
    private fun loadCities() {
        currentlyShowingFavorites = false
        title = getString(R.string.app_name)
        
        // Charger toutes les villes
        val cities = LocalDataSource.getAllCities()
        
        // Charger les favoris pour mettre à jour l'UI
        val favorites = if (userId > 0) {
            LocalDataSource.getFavorites(userId)
        } else {
            emptyList()
        }
        
        adapter.setUserInfo(userId, favorites)
        (recyclerView.adapter as CityAdapter).setUserInfo(userId, favorites)
        
        // Mettre à jour l'adaptateur avec les villes
        recyclerView.swapAdapter(CityAdapter(cities, 
            onItemClick = { city ->
                val intent = Intent(this@MainActivity, CityDetailActivity::class.java)
                intent.putExtra("CITY_ID", city.id)
                startActivity(intent)
            },
            onFavoriteClick = { city, isFavorite ->
                val message = if (isFavorite) {
                    getString(R.string.added_to_favorites)
                } else {
                    getString(R.string.removed_from_favorites)
                }
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        ).also { 
            it.setUserInfo(userId, favorites) 
            adapter = it
        }, false)
    }
    
    private fun loadFavorites() {
        currentlyShowingFavorites = true
        title = getString(R.string.favorites)
        
        if (userId <= 0) {
            Toast.makeText(this, R.string.error_login_required, Toast.LENGTH_SHORT).show()
            loadCities()
            return
        }
        
        val favorites = LocalDataSource.getFavorites(userId)
        
        recyclerView.swapAdapter(CityAdapter(favorites, 
            onItemClick = { city ->
                val intent = Intent(this@MainActivity, CityDetailActivity::class.java)
                intent.putExtra("CITY_ID", city.id)
                startActivity(intent)
            },
            onFavoriteClick = { city, isFavorite ->
                val message = if (isFavorite) {
                    getString(R.string.added_to_favorites)
                } else {
                    getString(R.string.removed_from_favorites)
                }
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                
                // Si on supprime un favori de la liste des favoris, actualiser
                if (!isFavorite) {
                    loadFavorites()
                }
            }
        ).also { 
            it.setUserInfo(userId, favorites)
            adapter = it
        }, false)
    }
    
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> {
                if (currentlyShowingFavorites) {
                    loadCities()
                }
            }
            R.id.nav_profile -> {
                // Rediriger vers la page de profil
                // À implémenter
            }
            R.id.nav_favorites -> {
                loadFavorites()
            }
            R.id.nav_language -> {
                val intent = Intent(this, LanguageSelectionActivity::class.java)
                startActivity(intent)
            }
            R.id.nav_logout -> {
                // Déconnecter l'utilisateur
                // Supprimer les préférences de connexion
                getSharedPreferences("user_prefs", MODE_PRIVATE).edit().clear().apply()
                userId = 0
                
                // Rediriger vers la page de connexion
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }
        
        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }
    
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_search -> {
                // Implémentation de la recherche
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else if (currentlyShowingFavorites) {
            loadCities()
        } else {
            super.onBackPressed()
        }
    }
} 