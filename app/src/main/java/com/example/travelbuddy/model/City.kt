package com.example.travelbuddy.model

import com.google.gson.annotations.SerializedName

data class City(
    val id: Int,
    val name: String,
    val country: String,
    val description: String,
    @SerializedName("imageUrl")
    val imageUrl: String
) 