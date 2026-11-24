package com.bombombakery.app.data.repository

import com.bombombakery.app.core.network.ApiClient
import com.bombombakery.app.core.network.api.DashboardApi
import com.bombombakery.app.core.util.safeApiCall
import com.bombombakery.app.data.model.DashboardResponse

class DashboardRepository(private val apiClient: ApiClient) {
    private fun api(): DashboardApi = apiClient.service(DashboardApi::class.java)

    suspend fun load(): Result<DashboardResponse> = safeApiCall { api().getDashboard() }
}
