package com.bombombakery.app.data.model

import com.google.gson.annotations.SerializedName

data class ExpenseDto(
    val id: Long,
    val category: String,
    val description: String,
    val amount: Int,
    @SerializedName("expense_date") val expenseDate: String,
    val creator: CreatorDto? = null,
)

data class CreateExpenseRequest(
    val category: String,
    val description: String,
    val amount: Int,
    @SerializedName("expense_date") val expenseDate: String,
)

data class ReportPeriodDto(
    val from: String,
    val to: String,
)

data class ChannelSalesDto(
    @SerializedName("channel_id") val channelId: Long,
    @SerializedName("channel_name") val channelName: String,
    @SerializedName("orders_count") val ordersCount: Int,
    @SerializedName("total_sales") val totalSales: Long,
)

data class TopVariantDto(
    @SerializedName("product_name") val productName: String,
    @SerializedName("variant_name") val variantName: String,
    @SerializedName("total_quantity") val totalQuantity: Int,
    @SerializedName("total_sales") val totalSales: Long,
)

data class ReportSummaryResponse(
    val period: ReportPeriodDto,
    @SerializedName("total_sales") val totalSales: Long,
    @SerializedName("total_expenses") val totalExpenses: Long,
    @SerializedName("completed_orders_count") val completedOrdersCount: Int,
    @SerializedName("sales_by_channel") val salesByChannel: List<ChannelSalesDto>,
    @SerializedName("top_variants") val topVariants: List<TopVariantDto>,
)

data class AuditLogDto(
    val id: Long,
    val email: String? = null,
    val event: String,
    @SerializedName("ip_address") val ipAddress: String? = null,
    val path: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
)
