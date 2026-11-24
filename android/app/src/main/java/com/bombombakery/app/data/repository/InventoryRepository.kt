package com.bombombakery.app.data.repository

import com.bombombakery.app.core.network.ApiClient
import com.bombombakery.app.core.network.api.InventoryApi
import com.bombombakery.app.core.util.safeApiCall
import com.bombombakery.app.data.model.AdjustStockRequest
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.data.model.ProductionRequest
import com.bombombakery.app.data.model.StockHistoryDto

class InventoryRepository(private val apiClient: ApiClient) {
    private fun api(): InventoryApi = apiClient.service(InventoryApi::class.java)

    suspend fun getInventory(search: String? = null): Result<List<ProductVariantDto>> = safeApiCall {
        api().getInventory(search = search?.trim()?.ifEmpty { null }).data
    }

    suspend fun getHistories(): Result<List<StockHistoryDto>> = safeApiCall {
        api().getHistories().data
    }

    suspend fun recordProduction(variantId: Long, quantity: Int, note: String?): Result<ProductVariantDto> =
        safeApiCall {
            api().recordProduction(variantId, ProductionRequest(quantity, note?.trim()?.ifEmpty { null })).data
        }

    suspend fun adjustStock(variantId: Long, physicalStock: Int, note: String): Result<ProductVariantDto> =
        safeApiCall {
            api().adjustStock(variantId, AdjustStockRequest(physicalStock, note.trim())).data
        }
}
