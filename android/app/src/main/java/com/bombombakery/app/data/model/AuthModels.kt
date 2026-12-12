package com.bombombakery.app.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String,
    @SerializedName("device_name") val deviceName: String = "android-app",
)

data class FirebaseLoginRequest(
    @SerializedName("id_token") val idToken: String,
    @SerializedName("device_name") val deviceName: String = "android-app",
)

data class UserDto(
    val id: Long,
    @SerializedName("firebase_uid") val firebaseUid: String? = null,
    val name: String,
    val email: String,
    val role: String,
    @SerializedName("is_active") val isActive: Boolean = true,
)

data class LoginResponse(
    val token: String,
    val user: UserDto,
)

data class MeResponse(
    val user: UserDto,
)
