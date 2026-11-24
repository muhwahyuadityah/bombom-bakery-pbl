package com.bombombakery.app.data.model

import com.google.gson.annotations.SerializedName

data class CreateUserRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String = "admin",
)

data class UpdateUserRequest(
    @SerializedName("is_active") val isActive: Boolean? = null,
)
