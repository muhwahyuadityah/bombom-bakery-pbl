package com.bombombakery.app.data.repository

import com.bombombakery.app.core.network.ApiClient
import com.bombombakery.app.core.network.api.OrderApi
import com.bombombakery.app.core.util.safeApiCall
import com.bombombakery.app.data.model.CreateOrderRequest
import com.bombombakery.app.data.model.OrderDto

class OrderRepository(private val apiClient: ApiClient) {
    private fun api(): OrderApi = apiClient.service(OrderApi::class.java)

    suspend fun getOrders(
        status: String? = null,
        channelId: Long? = null,
        search: String? = null,
    ): Result<List<OrderDto>> = safeApiCall {
        api().getOrders(
            status = status,
            channelId = channelId,
            search = search?.trim()?.ifEmpty { null },
        ).data
    }

    suspend fun getOrder(orderId: Long): Result<OrderDto> = safeApiCall {
        api().getOrder(orderId).data
    }

    suspend fun createOrder(request: CreateOrderRequest): Result<OrderDto> = safeApiCall {
        api().createOrder(request).data
    }

    suspend fun confirmOrder(orderId: Long): Result<OrderDto> = safeApiCall {
        api().confirmOrder(orderId).data
    }

    suspend fun completeOrder(orderId: Long): Result<OrderDto> = safeApiCall {
        api().completeOrder(orderId).data
    }

    suspend fun cancelOrder(orderId: Long): Result<OrderDto> = safeApiCall {
        api().cancelOrder(orderId).data
    }
}
