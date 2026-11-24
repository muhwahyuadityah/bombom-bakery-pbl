package com.bombombakery.app.core.network.api

import com.bombombakery.app.data.model.CreateOrderRequest
import com.bombombakery.app.data.model.DataWrapper
import com.bombombakery.app.data.model.OrderDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface OrderApi {
    @GET("orders")
    suspend fun getOrders(
        @Query("status") status: String? = null,
        @Query("channel_id") channelId: Long? = null,
        @Query("search") search: String? = null,
    ): DataWrapper<List<OrderDto>>

    @POST("orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): DataWrapper<OrderDto>

    @GET("orders/{id}")
    suspend fun getOrder(@Path("id") orderId: Long): DataWrapper<OrderDto>

    @POST("orders/{id}/confirm")
    suspend fun confirmOrder(@Path("id") orderId: Long): DataWrapper<OrderDto>

    @POST("orders/{id}/complete")
    suspend fun completeOrder(@Path("id") orderId: Long): DataWrapper<OrderDto>

    @POST("orders/{id}/cancel")
    suspend fun cancelOrder(@Path("id") orderId: Long): DataWrapper<OrderDto>
}
