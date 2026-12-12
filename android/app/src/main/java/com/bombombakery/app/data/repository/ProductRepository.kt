package com.bombombakery.app.data.repository

import com.bombombakery.app.core.network.ApiClient
import com.bombombakery.app.core.network.api.ProductApi
import com.bombombakery.app.core.util.safeApiCall
import com.bombombakery.app.data.model.ChannelPriceInput
import com.bombombakery.app.data.model.CreateProductRequest
import com.bombombakery.app.data.model.CreateVariantRequest
import com.bombombakery.app.data.model.ProductDto
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.data.model.SalesChannelDto
import com.bombombakery.app.data.model.UpdateChannelPricesRequest
import com.bombombakery.app.data.model.UpdateProductRequest
import com.bombombakery.app.data.model.UpdateVariantRequest
import okhttp3.MultipartBody

class ProductRepository(private val apiClient: ApiClient) {
    private fun api(): ProductApi = apiClient.service(ProductApi::class.java)

    suspend fun getChannels(): Result<List<SalesChannelDto>> = safeApiCall { api().getChannels().data }

    suspend fun getProducts(activeOnly: Boolean = false): Result<List<ProductDto>> = safeApiCall {
        api().getProducts(activeOnly = if (activeOnly) 1 else null).data
    }

    suspend fun createProduct(name: String, category: String): Result<ProductDto> = safeApiCall {
        api().createProduct(CreateProductRequest(name.trim(), category.trim())).data
    }

    suspend fun toggleProduct(productId: Long, isActive: Boolean): Result<ProductDto> = safeApiCall {
        api().updateProduct(productId, UpdateProductRequest(isActive = isActive)).data
    }

    suspend fun createVariant(
        productId: Long,
        name: String,
        sku: String?,
        minStock: Int,
        prices: List<ChannelPriceInput>,
    ): Result<ProductVariantDto> = safeApiCall {
        api().createVariant(
            productId,
            CreateVariantRequest(name.trim(), sku?.trim()?.ifEmpty { null }, minStock, prices),
        ).data
    }

    suspend fun toggleVariant(variantId: Long, isActive: Boolean): Result<ProductVariantDto> = safeApiCall {
        api().updateVariant(variantId, UpdateVariantRequest(isActive = isActive)).data
    }

    suspend fun updateChannelPrices(
        variantId: Long,
        prices: List<ChannelPriceInput>,
    ): Result<ProductVariantDto> = safeApiCall {
        api().updateChannelPrices(variantId, UpdateChannelPricesRequest(prices)).data
    }

    suspend fun uploadProductImage(
        productId: Long,
        image: MultipartBody.Part,
    ): Result<ProductDto> = safeApiCall {
        api().uploadProductImage(productId, image).data
    }

    suspend fun uploadVariantImage(
        variantId: Long,
        image: MultipartBody.Part,
    ): Result<ProductVariantDto> = safeApiCall {
        api().uploadVariantImage(variantId, image).data
    }

    suspend fun deleteProduct(productId: Long): Result<String> = safeApiCall {
        api().deleteProduct(productId).message
    }

    suspend fun deleteVariant(variantId: Long): Result<String> = safeApiCall {
        api().deleteVariant(variantId).message
    }
}
