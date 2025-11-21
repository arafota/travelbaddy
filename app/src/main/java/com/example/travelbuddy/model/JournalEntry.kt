package com.example.travelbuddy.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class JournalEntry(
    val id: Int = 0,
    val cityId: Int,
    val userId: Int,
    val photoPath: String,
    val caption: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable {
    fun getFormattedDate(): String {
        val date = Date(createdAt)
        return date.toString()
    }
} 