package com.bombombakery.app.core.network.api

import com.bombombakery.app.data.model.CreateUserRequest
import com.bombombakery.app.data.model.DataWrapper
import com.bombombakery.app.data.model.UpdateUserRequest
import com.bombombakery.app.data.model.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface UserApi {
    @GET("users")
    suspend fun getUsers(): DataWrapper<List<UserDto>>

    @POST("users")
    suspend fun createUser(@Body request: CreateUserRequest): DataWrapper<UserDto>

    @PATCH("users/{id}")
    suspend fun updateUser(
        @Path("id") userId: Long,
        @Body request: UpdateUserRequest,
    ): DataWrapper<UserDto>
}
