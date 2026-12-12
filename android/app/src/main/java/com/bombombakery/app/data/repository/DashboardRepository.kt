package com.bombombakery.app.data.repository

import com.bombombakery.app.core.network.ApiClient
import com.bombombakery.app.core.network.api.DashboardApi
import com.bombombakery.app.core.network.api.ProductApi
import com.bombombakery.app.core.util.safeApiCall
import com.bombombakery.app.data.model.DashboardResponse
import com.bombombakery.app.data.model.ProductVariantDto
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

data class DashboardUiData(
    val summary: DashboardResponse,
    val menuVariants: List<ProductVariantDto>,
)

class DashboardRepository(private val apiClient: ApiClient) {
    private fun api(): DashboardApi = apiClient.service(DashboardApi::class.java)
    private fun productApi(): ProductApi = apiClient.service(ProductApi::class.java)

    suspend fun load(): Result<DashboardUiData> = safeApiCall {
        coroutineScope {
            val summaryDeferred = async { api().getDashboard() }
            val productsDeferred = async {
                runCatching { productApi().getProducts(activeOnly = 1).data }.getOrDefault(emptyList())
            }
            val summary = summaryDeferred.await()
            val menuVariants = productsDeferred.await()
                .filter { it.isActive }
                .flatMap { product ->
                    product.variants
                        .filter { it.isActive }
                        .map { variant ->
                            variant.copy(
                                imageUrl = variant.imageUrl ?: product.imageUrl,
                                product = variant.product ?: com.bombombakery.app.data.model.ProductSummaryDto(
                                    id = product.id,
                                    name = product.name,
                                    category = product.category,
                                    imageUrl = product.imageUrl,
                                    isActive = product.isActive,
                                ),
                            )
                        }
                }
                .sortedWith(
                    compareByDescending<ProductVariantDto> { it.soldCount }
                        .thenByDescending { it.availableStock > 0 },
                )
            DashboardUiData(summary = summary, menuVariants = menuVariants)
        }
    }
}
