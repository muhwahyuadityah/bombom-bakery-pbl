package com.bombombakery.app.core.network.api

import com.bombombakery.app.data.model.CreateProductRequest
import com.bombombakery.app.data.model.CreateVariantRequest
import com.bombombakery.app.data.model.DataWrapper
import com.bombombakery.app.data.model.ProductDto
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.data.model.SalesChannelDto
import com.bombombakery.app.data.model.UpdateChannelPricesRequest
import com.bombombakery.app.data.model.UpdateProductRequest
import com.bombombakery.app.data.model.UpdateVariantRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductApi {
    @GET("channels")
    suspend fun getChannels(): DataWrapper<List<SalesChannelDto>>

    @GET("products")
    suspend fun getProducts(
        @Query("category") category: String? = null,
        @Query("active_only") activeOnly: Int? = null,
    ): DataWrapper<List<ProductDto>>

    @POST("products")
    suspend fun createProduct(@Body request: CreateProductRequest): DataWrapper<ProductDto>

    @PATCH("products/{id}")
    suspend fun updateProduct(
        @Path("id") productId: Long,
        @Body request: UpdateProductRequest,
    ): DataWrapper<ProductDto>

    @POST("products/{id}/variants")
    suspend fun createVariant(
        @Path("id") productId: Long,
        @Body request: CreateVariantRequest,
    ): DataWrapper<ProductVariantDto>

    @PATCH("variants/{id}")
    suspend fun updateVariant(
        @Path("id") variantId: Long,
        @Body request: UpdateVariantRequest,
    ): DataWrapper<ProductVariantDto>

    @PUT("variants/{id}/prices")
    suspend fun updateChannelPrices(
        @Path("id") variantId: Long,
        @Body request: UpdateChannelPricesRequest,
    ): DataWrapper<ProductVariantDto>
}
