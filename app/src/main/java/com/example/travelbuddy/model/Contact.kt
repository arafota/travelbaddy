package com.example.travelbuddy.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Contact(
    val id: Int = 0,
    val cityId: Int,
    val name: String,
    val phoneNumber: String,
    val note: String = ""
) : Parcelable 