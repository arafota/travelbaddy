package com.example.travelbuddy.util

import android.content.Context
import com.example.travelbuddy.data.LocalDataSource
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

object MapUtil {

    // Coordonnées pour les villes principales (correspondant aux données dans LocalDataSource)
    private val cityCoordinates = mapOf(
        1 to LatLng(48.8566, 2.3522),      // Paris
        2 to LatLng(51.5074, -0.1278),     // Londres
        3 to LatLng(40.7128, -74.0060),    // New York
        4 to LatLng(35.6762, 139.6503),    // Tokyo
        5 to LatLng(41.9028, 12.4964)      // Rome
    )

    /**
     * Configure la carte Google avec les marqueurs des villes
     */
    fun setupMap(map: GoogleMap, cityId: Int? = null) {
        // Si un cityId est fourni, ajouter uniquement cette ville
        if (cityId != null && cityCoordinates.containsKey(cityId)) {
            val coordinates = cityCoordinates[cityId]!!
            val city = LocalDataSource.getCityById(cityId)
            
            map.addMarker(
                MarkerOptions()
                    .position(coordinates)
                    .title(city?.name ?: "")
                    .snippet(city?.country ?: "")
            )
            
            // Zoomer sur cette ville
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(coordinates, 10f))
            return
        }
        
        // Ajouter toutes les villes si aucun cityId n'est fourni
        for ((id, coordinates) in cityCoordinates) {
            val city = LocalDataSource.getCityById(id)
            map.addMarker(
                MarkerOptions()
                    .position(coordinates)
                    .title(city?.name ?: "")
                    .snippet(city?.country ?: "")
            )
        }
        
        // Vue d'ensemble mondiale par défaut
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(0.0, 0.0), 2f))
    }
    
    /**
     * Obtient les coordonnées d'une ville par son ID
     */
    fun getCityCoordinates(cityId: Int): LatLng? {
        return cityCoordinates[cityId]
    }
} 