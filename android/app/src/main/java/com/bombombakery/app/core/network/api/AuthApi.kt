package com.bombombakery.app.core.network.api

import com.bombombakery.app.data.model.LoginRequest
import com.bombombakery.app.data.model.LoginResponse
import com.bombombakery.app.data.model.MeResponse
import com.bombombakery.app.data.model.MessageResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("me")
    suspend fun me(): MeResponse

    @POST("logout")
    suspend fun logout(): MessageResponse
}
