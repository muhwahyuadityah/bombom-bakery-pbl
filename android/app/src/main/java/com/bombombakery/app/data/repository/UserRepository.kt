package com.bombombakery.app.data.repository

import com.bombombakery.app.core.network.ApiClient
import com.bombombakery.app.core.network.api.UserApi
import com.bombombakery.app.core.util.safeApiCall
import com.bombombakery.app.data.model.CreateUserRequest
import com.bombombakery.app.data.model.UpdateUserRequest
import com.bombombakery.app.data.model.UserDto

class UserRepository(private val apiClient: ApiClient) {
    private fun api(): UserApi = apiClient.service(UserApi::class.java)

    suspend fun getUsers(): Result<List<UserDto>> = safeApiCall { api().getUsers().data }

    suspend fun createAdmin(name: String, email: String, password: String): Result<UserDto> = safeApiCall {
        api().createUser(CreateUserRequest(name.trim(), email.trim(), password, "admin")).data
    }

    suspend fun setUserActive(userId: Long, isActive: Boolean): Result<UserDto> = safeApiCall {
        api().updateUser(userId, UpdateUserRequest(isActive = isActive)).data
    }
}
