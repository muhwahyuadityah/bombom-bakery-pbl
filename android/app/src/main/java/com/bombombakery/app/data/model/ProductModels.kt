package com.bombombakery.app.data.model

import com.google.gson.annotations.SerializedName

data class SalesChannelDto(
    val id: Long,
    val code: String,
    val name: String,
    @SerializedName("is_active") val isActive: Boolean,
)

data class ChannelPriceDto(
    val id: Long,
    @SerializedName("variant_id") val variantId: Long,
    @SerializedName("channel_id") val channelId: Long,
    val price: Int,
    val channel: SalesChannelDto? = null,
)

data class ProductSummaryDto(
    val id: Long,
    val name: String,
    val category: String,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("is_active") val isActive: Boolean = true,
)

data class ProductVariantDto(
    val id: Long,
    @SerializedName("product_id") val productId: Long,
    val sku: String?,
    val name: String,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("physical_stock") val physicalStock: Int,
    @SerializedName("reserved_stock") val reservedStock: Int,
    @SerializedName("minimum_stock") val minimumStock: Int,
    @SerializedName("available_stock") val availableStock: Int,
    @SerializedName("is_low_stock") val isLowStock: Boolean,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("sold_last_30d") val soldLast30d: Int? = 0,
    val product: ProductSummaryDto? = null,
    @SerializedName("channel_prices") val channelPrices: List<ChannelPriceDto> = emptyList(),
) {
    val soldCount: Int get() = soldLast30d ?: 0
}

data class ProductDto(
    val id: Long,
    val name: String,
    val category: String,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("is_active") val isActive: Boolean,
    val variants: List<ProductVariantDto> = emptyList(),
)

data class CreateProductRequest(
    val name: String,
    val category: String,
)

data class UpdateProductRequest(
    val name: String? = null,
    val category: String? = null,
    @SerializedName("is_active") val isActive: Boolean? = null,
)

data class ChannelPriceInput(
    @SerializedName("channel_id") val channelId: Long,
    val price: Int,
)

data class CreateVariantRequest(
    val name: String,
    val sku: String?,
    @SerializedName("minimum_stock") val minimumStock: Int = 5,
    val prices: List<ChannelPriceInput> = emptyList(),
)

data class UpdateVariantRequest(
    val name: String? = null,
    @SerializedName("minimum_stock") val minimumStock: Int? = null,
    @SerializedName("is_active") val isActive: Boolean? = null,
)

data class UpdateChannelPricesRequest(
    val prices: List<ChannelPriceInput>,
)

fun ProductVariantDto.outletPrice(): Int? =
    channelPrices.firstOrNull { it.channel?.code == "outlet" }?.price
        ?: channelPrices.firstOrNull()?.price

fun ProductVariantDto.ojolPrice(): Int? =
    channelPrices.firstOrNull { it.channel?.code in setOf("grabfood", "gofood", "shopeefood") }?.price
