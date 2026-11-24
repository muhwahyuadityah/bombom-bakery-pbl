package com.bombombakery.app.data.model

import com.google.gson.annotations.SerializedName

data class OrderItemDto(
    val id: Long,
    @SerializedName("order_id") val orderId: Long,
    @SerializedName("variant_id") val variantId: Long?,
    @SerializedName("product_name_snapshot") val productNameSnapshot: String,
    @SerializedName("variant_name_snapshot") val variantNameSnapshot: String,
    val quantity: Int,
    @SerializedName("unit_price") val unitPrice: Int,
    @SerializedName("line_total") val lineTotal: Int,
    val variant: ProductVariantDto? = null,
)

data class OrderDto(
    val id: Long,
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("channel_id") val channelId: Long,
    @SerializedName("customer_name") val customerName: String?,
    @SerializedName("customer_contact") val customerContact: String?,
    val status: String,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("total_amount") val totalAmount: Int,
    val notes: String?,
    @SerializedName("stock_allocated") val stockAllocated: Boolean,
    @SerializedName("stock_deducted") val stockDeducted: Boolean,
    @SerializedName("created_at") val createdAt: String?,
    val channel: SalesChannelDto? = null,
    val items: List<OrderItemDto> = emptyList(),
    val creator: CreatorDto? = null,
)

data class OrderItemRequest(
    @SerializedName("variant_id") val variantId: Long,
    val quantity: Int,
)

data class CreateOrderRequest(
    @SerializedName("channel_id") val channelId: Long,
    @SerializedName("customer_name") val customerName: String?,
    @SerializedName("customer_contact") val customerContact: String?,
    @SerializedName("payment_method") val paymentMethod: String,
    val notes: String?,
    @SerializedName("confirm_immediately") val confirmImmediately: Boolean = false,
    val items: List<OrderItemRequest>,
)

data class DashboardResponse(
    @SerializedName("today_orders_count") val todayOrdersCount: Int,
    @SerializedName("active_orders_count") val activeOrdersCount: Int,
    @SerializedName("today_sales_amount") val todaySalesAmount: Int,
    @SerializedName("low_stock_variants") val lowStockVariants: List<ProductVariantDto>,
    @SerializedName("recent_orders") val recentOrders: List<OrderDto>,
)
