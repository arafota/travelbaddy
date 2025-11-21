package com.example.travelbuddy.data

import android.content.Context
import android.util.Log
import com.example.travelbuddy.model.City
import com.example.travelbuddy.model.Contact
import com.example.travelbuddy.model.JournalEntry
import com.example.travelbuddy.model.TokenResponse
import com.example.travelbuddy.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Classe qui fournit des données via une connexion à une base de données MySQL (XAMPP)
 */
object LocalDataSource {
    
    private const val TAG = "LocalDataSource"
    
    // Clé Google Maps (à remplacer par votre clé réelle)
    const val GOOGLE_MAPS_API_KEY = "YOUR_GOOGLE_MAPS_API_KEY"
    
    // Initialisation de la connexion à la base de données
    fun initialize(context: Context) {
        // Lancement de la connexion en arrière-plan
        CoroutineScope(Dispatchers.IO).launch {
            val connected = MySqlConnector.connect()
            if (connected) {
                Log.d(TAG, "Connexion à la base de données XAMPP réussie")
            } else {
                Log.e(TAG, "Échec de la connexion à la base de données XAMPP")
                // En cas d'échec, on pourrait ici basculer sur une base de données locale (SQLite)
            }
        }
    }
    
    // Méthodes pour la gestion des villes
    
    fun getAllCities(): List<City> {
        return runBlocking { MySqlConnector.getAllCities() }
    }
    
    fun getCityById(cityId: Int): City? {
        return runBlocking { MySqlConnector.getCityById(cityId) }
    }
    
    // Méthodes pour la gestion des utilisateurs
    
    fun registerUser(user: User): User? {
        return runBlocking { MySqlConnector.registerUser(user) }
    }
    
    fun loginUser(email: String, password: String): TokenResponse? {
        return runBlocking { MySqlConnector.loginUser(email, password) }
    }
    
    // Méthodes pour la gestion des favoris
    
    fun getFavorites(userId: Int): List<City> {
        return runBlocking { MySqlConnector.getFavorites(userId) }
    }
    
    fun addFavorite(userId: Int, cityId: Int): Boolean {
        return runBlocking { MySqlConnector.addFavorite(userId, cityId) }
    }
    
    fun removeFavorite(userId: Int, cityId: Int): Boolean {
        return runBlocking { MySqlConnector.removeFavorite(userId, cityId) }
    }
    
    // Méthodes pour la gestion des contacts
    
    fun getContactsForCity(cityId: Int): List<Contact> {
        return runBlocking { MySqlConnector.getContactsForCity(cityId) }
    }
    
    fun addContact(contact: Contact): Contact? {
        return runBlocking { MySqlConnector.addContact(contact) }
    }
    
    fun deleteContact(contactId: Int): Boolean {
        return runBlocking { MySqlConnector.deleteContact(contactId) }
    }
    
    // Méthodes pour la gestion du journal

    fun getJournalEntriesForCity(cityId: Int): List<JournalEntry> {
        return runBlocking { MySqlConnector.getJournalEntriesForCity(cityId) }
    }
    fun addJournalEntry(entry: JournalEntry): Long {
        return runBlocking { MySqlConnector.addJournalEntry(entry) }
    }
    
    fun deleteJournalEntry(entryId: Int): Boolean {
        return runBlocking { MySqlConnector.deleteJournalEntry(entryId) }
    }
    
    // Fermeture de la connexion
    fun closeConnection() {
        MySqlConnector.disconnect()
        Log.d(TAG, "Connexion à la base de données fermée")
    }
} 