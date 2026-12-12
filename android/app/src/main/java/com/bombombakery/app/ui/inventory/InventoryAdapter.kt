package com.bombombakery.app.ui.inventory

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.R
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.databinding.ItemInventoryCardBinding

class InventoryAdapter(
    private val onRecordProduction: (ProductVariantDto) -> Unit,
    private val onAdjustStock: (ProductVariantDto) -> Unit,
) : RecyclerView.Adapter<InventoryAdapter.VH>() {

    private val items = mutableListOf<ProductVariantDto>()

    fun submitList(newItems: List<ProductVariantDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemInventoryCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val b = holder.binding
        val ctx = b.root.context

        val productTitle = item.product?.name?.let { "$it — ${item.name}" } ?: item.name
        b.tvProductVariant.text = productTitle
        val skuPart = item.sku?.takeIf { it.isNotBlank() }?.let { "$it • " } ?: ""
        b.tvSkuMin.text = "${skuPart}Min. stok ${item.minimumStock} pcs"

        b.tvLowStockBadge.visibility = View.VISIBLE
        when {
            item.availableStock <= 0 -> {
                b.tvLowStockBadge.text = "HABIS"
                b.tvLowStockBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, R.color.bakery_error_bg),
                )
                b.tvLowStockBadge.setTextColor(ContextCompat.getColor(ctx, R.color.bakery_error))
                b.boxAvailable.setBackgroundResource(R.drawable.bg_tonal_error)
                b.tvAvailableStock.setTextColor(ContextCompat.getColor(ctx, R.color.bakery_error))
            }
            item.isLowStock -> {
                b.tvLowStockBadge.text = "MENIPIS"
                b.tvLowStockBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, R.color.bakery_warning_bg),
                )
                b.tvLowStockBadge.setTextColor(ContextCompat.getColor(ctx, R.color.bakery_warning))
                b.boxAvailable.setBackgroundResource(R.drawable.bg_tonal_yellow)
                b.tvAvailableStock.setTextColor(ContextCompat.getColor(ctx, R.color.bakery_primary_dark))
            }
            else -> {
                b.tvLowStockBadge.text = "AMAN"
                b.tvLowStockBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, R.color.bakery_success_bg),
                )
                b.tvLowStockBadge.setTextColor(ContextCompat.getColor(ctx, R.color.bakery_success))
                b.boxAvailable.setBackgroundResource(R.drawable.bg_tonal_success)
                b.tvAvailableStock.setTextColor(ContextCompat.getColor(ctx, R.color.bakery_success))
            }
        }

        b.tvPhysicalStock.text = item.physicalStock.toString()
        b.tvReservedStock.text = item.reservedStock.toString()
        b.tvAvailableStock.text = item.availableStock.toString()

        b.btnRecordProduction.setOnClickListener { onRecordProduction(item) }
        b.btnAdjustStock.setOnClickListener { onAdjustStock(item) }
    }

    override fun getItemCount(): Int = items.size

    class VH(val binding: ItemInventoryCardBinding) : RecyclerView.ViewHolder(binding.root)
}
