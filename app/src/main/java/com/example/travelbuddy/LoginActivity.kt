package com.example.travelbuddy

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.travelbuddy.data.LocalDataSource
import com.example.travelbuddy.model.TokenResponse

class LoginActivity : AppCompatActivity() {
    
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private lateinit var registerTextView: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        
        // Si l'utilisateur est déjà connecté, redirection vers MainActivity
        if (isUserLoggedIn()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        
        // Initialisation des vues
        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        loginButton = findViewById(R.id.loginButton)
        registerTextView = findViewById(R.id.registerTextView)
        
        // Configurer les événements
        loginButton.setOnClickListener {
            attemptLogin()
        }
        
        registerTextView.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
    
    private fun isUserLoggedIn(): Boolean {
        val sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)
        return sharedPreferences.getString("token", null) != null
    }
    
    private fun attemptLogin() {
        val email = emailEditText.text.toString()
        val password = passwordEditText.text.toString()
        
        // Validation simple
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.error_fields_required, Toast.LENGTH_SHORT).show()
            return
        }
        
        // Vérification des identifiants localement
        val tokenResponse = LocalDataSource.loginUser(email, password)
        
        if (tokenResponse != null) {
            // Stockage du token et de l'ID utilisateur
            saveUserSession(tokenResponse.token, tokenResponse.userId)
            
            // Redirection vers la page principale
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            // Affichage d'un message d'erreur
            Toast.makeText(this, R.string.error_login_failed, Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun saveUserSession(token: String, userId: Int) {
        val sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("token", token)
        editor.putInt("user_id", userId)
        editor.apply()
    }
} 