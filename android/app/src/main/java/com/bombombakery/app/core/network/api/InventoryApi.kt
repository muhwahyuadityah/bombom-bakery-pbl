package com.bombombakery.app.core.network.api

import com.bombombakery.app.data.model.AdjustStockRequest
import com.bombombakery.app.data.model.DataWrapper
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.data.model.ProductionRequest
import com.bombombakery.app.data.model.StockHistoryDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface InventoryApi {
    @GET("inventory")
    suspend fun getInventory(
        @Query("search") search: String? = null,
        @Query("low_stock_only") lowStockOnly: Int? = null,
    ): DataWrapper<List<ProductVariantDto>>

    @GET("stock-histories")
    suspend fun getHistories(
        @Query("variant_id") variantId: Long? = null,
    ): DataWrapper<List<StockHistoryDto>>

    @POST("inventory/{id}/production")
    suspend fun recordProduction(
        @Path("id") variantId: Long,
        @Body request: ProductionRequest,
    ): DataWrapper<ProductVariantDto>

    @POST("inventory/{id}/adjust")
    suspend fun adjustStock(
        @Path("id") variantId: Long,
        @Body request: AdjustStockRequest,
    ): DataWrapper<ProductVariantDto>
}
