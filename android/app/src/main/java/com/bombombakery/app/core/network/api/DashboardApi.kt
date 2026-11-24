package com.bombombakery.app.core.network.api

import com.bombombakery.app.data.model.DashboardResponse
import retrofit2.http.GET

interface DashboardApi {
    @GET("dashboard")
    suspend fun getDashboard(): DashboardResponse
}
