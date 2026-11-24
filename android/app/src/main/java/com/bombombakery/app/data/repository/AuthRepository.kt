package com.bombombakery.app.data.repository

import com.bombombakery.app.core.network.ApiClient
import com.bombombakery.app.core.network.api.AuthApi
import com.bombombakery.app.core.security.TokenManager
import com.bombombakery.app.core.util.safeApiCall
import com.bombombakery.app.data.model.LoginRequest
import com.bombombakery.app.data.model.UserDto

class AuthRepository(
    private val apiClient: ApiClient,
    private val tokenManager: TokenManager,
) {
    private fun api(): AuthApi = apiClient.service(AuthApi::class.java)

    suspend fun login(email: String, password: String): Result<UserDto> = safeApiCall {
        val response = api().login(LoginRequest(email = email.trim(), password = password))
        tokenManager.saveSession(
            token = response.token,
            userId = response.user.id,
            name = response.user.name,
            email = response.user.email,
            role = response.user.role,
        )
        response.user
    }

    suspend fun logout() {
        runCatching { api().logout() }
        tokenManager.clearSession()
    }
}
