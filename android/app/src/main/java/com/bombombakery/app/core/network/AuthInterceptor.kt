package com.bombombakery.app.core.network

import com.bombombakery.app.core.security.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val builder = original.newBuilder()
            .header("Accept", "application/json")

        val token = tokenManager.getToken()
        if (!token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        }

        val response = chain.proceed(builder.build())
        val isLoginRequest = original.url.encodedPath.endsWith("/login")
        if (response.code == 401 && !isLoginRequest) {
            tokenManager.notifyUnauthorized()
        }
        return response
    }
}
