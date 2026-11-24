package com.bombombakery.app

import android.app.Application
import com.bombombakery.app.core.network.ApiClient
import com.bombombakery.app.core.security.TokenManager

class BombomApp : Application() {
    lateinit var tokenManager: TokenManager
        private set

    lateinit var apiClient: ApiClient
        private set

    override fun onCreate() {
        super.onCreate()
        tokenManager = TokenManager(this)
        apiClient = ApiClient(tokenManager)
    }
}
