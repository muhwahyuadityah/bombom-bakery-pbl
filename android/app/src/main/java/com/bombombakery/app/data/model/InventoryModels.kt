package com.bombombakery.app.data.model

import com.google.gson.annotations.SerializedName

data class ProductionRequest(
    val quantity: Int,
    val note: String? = null,
)

data class AdjustStockRequest(
    @SerializedName("physical_stock") val physicalStock: Int,
    val note: String,
)

data class CreatorDto(
    val id: Long,
    val name: String,
)

data class StockHistoryDto(
    val id: Long,
    @SerializedName("variant_id") val variantId: Long,
    val type: String,
    @SerializedName("quantity_change") val quantityChange: Int,
    @SerializedName("physical_before") val physicalBefore: Int,
    @SerializedName("physical_after") val physicalAfter: Int,
    @SerializedName("reserved_before") val reservedBefore: Int,
    @SerializedName("reserved_after") val reservedAfter: Int,
    val note: String?,
    @SerializedName("created_at") val createdAt: String?,
    val variant: ProductVariantDto? = null,
    val creator: CreatorDto? = null,
)
