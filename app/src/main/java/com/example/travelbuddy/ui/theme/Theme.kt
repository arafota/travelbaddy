package com.example.travelbuddy.ui.theme

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import java.util.*

object Theme {
    // Constantes pour les thèmes
    const val MODE_LIGHT = 1
    const val MODE_DARK = 2
    const val MODE_SYSTEM = 0
    
    // Changer le thème de l'application
    fun applyTheme(themeMode: Int) {
        when (themeMode) {
            MODE_LIGHT -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            MODE_DARK -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            MODE_SYSTEM -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }
    
    // Charger le thème sauvegardé
    fun loadSavedTheme(context: Context) {
        val sharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val themeMode = sharedPreferences.getInt("theme_mode", MODE_SYSTEM)
        applyTheme(themeMode)
    }
    
    // Sauvegarder la préférence de thème
    fun saveThemePreference(context: Context, themeMode: Int) {
        val sharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        sharedPreferences.edit().putInt("theme_mode", themeMode).apply()
    }
    
    // Charger la langue sauvegardée
    fun loadSavedLanguage(context: Context) {
        val sharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val languageCode = sharedPreferences.getString("language", "") ?: ""
        
        if (languageCode.isNotEmpty()) {
            setLocale(context, languageCode)
        }
    }
    
    // Changer la langue de l'application
    private fun setLocale(context: Context, languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }
} 