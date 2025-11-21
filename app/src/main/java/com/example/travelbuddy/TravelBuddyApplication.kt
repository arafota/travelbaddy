package com.example.travelbuddy

import android.app.Application
import android.util.Log
import com.example.travelbuddy.data.LocalDataSource

class TravelBuddyApplication : Application() {
    
    companion object {
        private const val TAG = "TravelBuddyApplication"
    }
    
    override fun onCreate() {
        super.onCreate()
        
        Log.d(TAG, "Initialisation de l'application")
        
        // Initialiser LocalDataSource
        LocalDataSource.initialize(applicationContext)
    }
    
    override fun onTerminate() {
        super.onTerminate()
        
        Log.d(TAG, "Fermeture de l'application")
        
        // Fermer la connexion à la base de données
        LocalDataSource.closeConnection()
    }
} 