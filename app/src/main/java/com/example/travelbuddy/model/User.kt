package com.example.travelbuddy.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int = 0,
    val username: String = "",
    val email: String = "",
    val password: String = "",
    @SerializedName("profileImageUrl")
    val profileImageUrl: String? = null,
    @SerializedName("verificationToken")
    val verificationToken: String? = null,
    @SerializedName("isVerified")
    val isVerified: Boolean = false
)

data class TokenResponse(
    val token: String,
    @SerializedName("userId")
    val userId: Int
) 