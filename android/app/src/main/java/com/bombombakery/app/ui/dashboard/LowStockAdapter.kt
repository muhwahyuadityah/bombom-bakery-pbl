package com.bombombakery.app.ui.dashboard

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.R
import com.bombombakery.app.core.ui.ProductImageHelper
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.databinding.ItemLowStockCardBinding

class LowStockAdapter(
    private val apiBaseUrl: String,
    private val items: MutableList<ProductVariantDto> = mutableListOf(),
) : RecyclerView.Adapter<LowStockAdapter.VH>() {

    fun submitList(newItems: List<ProductVariantDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemLowStockCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val b = holder.binding
        val productName = item.product?.name?.let { "$it - ${item.name}" } ?: item.name
        b.tvVariantName.text = productName
        b.tvProductCategory.text = item.product?.category ?: "Varian"
        ProductImageHelper.bindThumbnail(
            b.ivVariantPhoto,
            apiBaseUrl,
            item.imageUrl ?: item.product?.imageUrl,
        )
        b.tvPhysical.text = "${item.physicalStock} pcs"
        b.tvReserved.text = "${item.reservedStock} pcs"
        b.tvAvailable.text = "${item.availableStock} pcs"

        val ctx = b.root.context
        if (item.availableStock <= 0) {
            b.tvStockBadge.text = "Habis"
            b.tvStockBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.bakery_error_bg))
            b.tvStockBadge.setTextColor(ContextCompat.getColor(ctx, R.color.bakery_error))
        } else {
            b.tvStockBadge.text = "Menipis"
            b.tvStockBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.bakery_warning_bg))
            b.tvStockBadge.setTextColor(ContextCompat.getColor(ctx, R.color.bakery_warning))
        }
    }

    override fun getItemCount(): Int = items.size

    class VH(val binding: ItemLowStockCardBinding) : RecyclerView.ViewHolder(binding.root)
}
