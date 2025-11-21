package com.example.travelbuddy

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class LanguageSelectionActivity : AppCompatActivity() {
    
    private lateinit var radioGroup: RadioGroup
    private lateinit var frenchRadio: RadioButton
    private lateinit var englishRadio: RadioButton
    private lateinit var applyButton: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_language_selection)
        
        // Initialisation des vues
        radioGroup = findViewById(R.id.languageRadioGroup)
        frenchRadio = findViewById(R.id.frenchRadio)
        englishRadio = findViewById(R.id.englishRadio)
        applyButton = findViewById(R.id.applyLanguageButton)
        
        // Sélectionner la langue courante
        val currentLang = getCurrentLocale().language
        when (currentLang) {
            "fr" -> frenchRadio.isChecked = true
            "en" -> englishRadio.isChecked = true
        }
        
        // Configurer le bouton d'application
        applyButton.setOnClickListener {
            val selectedLang = when (radioGroup.checkedRadioButtonId) {
                R.id.frenchRadio -> "fr"
                R.id.englishRadio -> "en"
                else -> "fr" // Français par défaut
            }
            
            if (selectedLang != currentLang) {
                // Sauvegarder la préférence de langue
                saveLanguagePreference(selectedLang)
                
                // Changer la langue et redémarrer l'application
                setLocale(selectedLang)
                restartApp()
            } else {
                finish()
            }
        }
    }
    
    private fun getCurrentLocale(): Locale {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            resources.configuration.locales.get(0)
        } else {
            @Suppress("DEPRECATION")
            resources.configuration.locale
        }
    }
    
    private fun saveLanguagePreference(langCode: String) {
        val sharedPreferences = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("language", langCode)
        editor.apply()
    }
    
    private fun setLocale(langCode: String) {
        val locale = Locale(langCode)
        Locale.setDefault(locale)
        val config = Configuration()
        config.locale = locale
        resources.updateConfiguration(config, resources.displayMetrics)
    }
    
    private fun restartApp() {
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        finish()
    }
} 