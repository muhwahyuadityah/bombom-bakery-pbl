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
        val skuText = item.sku?.takeIf { it.isNotBlank() } ?: "-"
        b.tvSkuMin.text = "SKU: $skuText • Batas Min: ${item.minimumStock}"

        b.tvLowStockBadge.visibility = if (item.isLowStock) View.VISIBLE else View.GONE
        b.tvPhysicalStock.text = item.physicalStock.toString()
        b.tvReservedStock.text = item.reservedStock.toString()
        b.tvAvailableStock.text = item.availableStock.toString()
        b.tvAvailableStock.setTextColor(
            ContextCompat.getColor(
                ctx,
                if (item.isLowStock) R.color.bakery_error else R.color.bakery_success,
            ),
        )

        b.btnRecordProduction.setOnClickListener { onRecordProduction(item) }
        b.btnAdjustStock.setOnClickListener { onAdjustStock(item) }
    }

    override fun getItemCount(): Int = items.size

    class VH(val binding: ItemInventoryCardBinding) : RecyclerView.ViewHolder(binding.root)
}
