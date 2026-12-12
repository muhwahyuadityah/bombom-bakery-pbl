package com.bombombakery.app.ui.orders

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.R
import com.bombombakery.app.core.ui.ProductImageHelper
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.databinding.ItemOrderPickerBinding

class OrderPickerAdapter(
    private val apiBaseUrl: String,
    private val onCartChanged: () -> Unit,
) : RecyclerView.Adapter<OrderPickerAdapter.VH>() {

    data class PickerRow(
        val productName: String,
        val category: String,
        val productImageUrl: String?,
        val variant: ProductVariantDto,
    )

    private val rows = mutableListOf<PickerRow>()
    private val quantities = mutableMapOf<Long, Int>()
    private var selectedChannelId: Long = 0L

    fun submitCartRows(cartRows: List<PickerRow>, channelId: Long) {
        rows.clear()
        rows.addAll(cartRows)
        selectedChannelId = channelId
        notifyDataSetChanged()
        onCartChanged()
    }

    fun addOrIncrement(row: PickerRow) {
        val id = row.variant.id
        val current = quantities[id] ?: 0
        quantities[id] = current + 1
        val existingIdx = rows.indexOfFirst { it.variant.id == id }
        if (existingIdx >= 0) {
            notifyItemChanged(existingIdx)
        } else {
            rows.add(row)
            notifyItemInserted(rows.lastIndex)
        }
        onCartChanged()
    }

    fun setChannel(channelId: Long) {
        selectedChannelId = channelId
        notifyDataSetChanged()
        onCartChanged()
    }

    fun getSelectedItems(): Map<Long, Int> = quantities.filterValues { it > 0 }

    fun getAllQuantities(): Map<Long, Int> = quantities.toMap()

    fun getPriceFor(variant: ProductVariantDto): Int? {
        return variant.channelPrices.firstOrNull { it.channelId == selectedChannelId }?.price
    }

    fun computeTotal(): Pair<Int, Int> {
        var totalQty = 0
        var totalAmount = 0
        for (row in rows) {
            val qty = quantities[row.variant.id] ?: 0
            if (qty > 0) {
                val price = getPriceFor(row.variant) ?: 0
                totalQty += qty
                totalAmount += qty * price
            }
        }
        return totalQty to totalAmount
    }

    fun hasInsufficientAvailableStock(): Boolean {
        return rows.any { (quantities[it.variant.id] ?: 0) > it.variant.availableStock }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemOrderPickerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val row = rows[position]
        val v = row.variant
        val b = holder.binding
        val ctx = b.root.context
        val qty = quantities[v.id] ?: 0
        val unitPrice = getPriceFor(v)

        b.tvProductVariant.text = "${row.productName} — ${v.name}"
        ProductImageHelper.bindThumbnail(b.ivVariantPhoto, apiBaseUrl, v.imageUrl ?: row.productImageUrl)
        b.tvChannelPrice.text = unitPrice?.let(Formatters::rupiah) ?: "Harga kanal belum diatur"

        val stockText = if (v.availableStock <= 0) "Stok Habis" else "Tersedia ${v.availableStock} pcs"
        b.tvStockHint.text = stockText
        val bad = v.availableStock <= 0 || qty > v.availableStock
        b.tvStockHint.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(ctx, if (bad) R.color.bakery_error_bg else R.color.bakery_surface_low),
        )
        b.tvStockHint.setTextColor(
            ContextCompat.getColor(ctx, if (bad) R.color.bakery_error else R.color.bakery_text_secondary),
        )

        b.tvQuantity.text = qty.toString()
        b.btnMinus.isEnabled = qty > 0
        b.btnPlus.isEnabled = unitPrice != null

        b.btnMinus.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            val current = quantities[v.id] ?: 0
            if (current <= 1) {
                quantities.remove(v.id)
                rows.removeAt(pos)
                notifyItemRemoved(pos)
            } else {
                quantities[v.id] = current - 1
                notifyItemChanged(pos)
            }
            onCartChanged()
        }

        b.btnPlus.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            val current = quantities[v.id] ?: 0
            quantities[v.id] = current + 1
            notifyItemChanged(pos)
            onCartChanged()
        }
    }

    override fun getItemCount(): Int = rows.size

    class VH(val binding: ItemOrderPickerBinding) : RecyclerView.ViewHolder(binding.root)
}
