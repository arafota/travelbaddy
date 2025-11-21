package com.example.travelbuddy.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.travelbuddy.R
import java.io.File

/**
 * Utilitaire pour gérer les intents implicites
 */
object IntentUtil {
    
    /**
     * Crée un intent pour passer un appel téléphonique
     */
    fun createCallIntent(phoneNumber: String): Intent {
        return Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phoneNumber")
        }
    }
    
    /**
     * Crée un intent pour envoyer un SMS
     */
    fun createSmsIntent(phoneNumber: String, message: String = ""): Intent {
        return Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$phoneNumber")
            putExtra("sms_body", message)
        }
    }
    
    /**
     * Crée un intent pour faire une recherche Google
     */
    fun createSearchIntent(query: String): Intent {
        return Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")
        }
    }
    
    /**
     * Crée un intent pour prendre une photo
     */
    fun createTakePictureIntent(context: Context, photoFile: File): Intent? {
        return Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { takePictureIntent ->
            takePictureIntent.resolveActivity(context.packageManager)?.also {
                val photoURI = FileProvider.getUriForFile(
                    context,
                    "com.example.travelbuddy.fileprovider",
                    photoFile
                )
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                return takePictureIntent
            }
        }
        
        Toast.makeText(context, R.string.error_no_camera_app, Toast.LENGTH_SHORT).show()
        return null
    }
    
    /**
     * Crée un intent pour sélectionner une image depuis la galerie
     */
    fun createPickImageIntent(): Intent {
        return Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
    }
    
    /**
     * Crée un intent pour partager du contenu
     */
    fun createShareIntent(title: String, content: String): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
    }
} 