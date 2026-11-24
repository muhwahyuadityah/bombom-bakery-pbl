package com.bombombakery.app.ui.orders

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.R
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.databinding.ItemOrderPickerBinding

class OrderPickerAdapter(
    private val onQtyChanged: () -> Unit,
) : RecyclerView.Adapter<OrderPickerAdapter.VH>() {

    data class PickerRow(
        val productName: String,
        val variant: ProductVariantDto,
    )

    private val rows = mutableListOf<PickerRow>()
    private val quantities = mutableMapOf<Long, Int>()
    private var selectedChannelId: Long = 0L

    fun submitCatalog(newRows: List<PickerRow>, channelId: Long) {
        rows.clear()
        rows.addAll(newRows)
        selectedChannelId = channelId
        notifyDataSetChanged()
        onQtyChanged()
    }

    fun setChannel(channelId: Long) {
        selectedChannelId = channelId
        notifyDataSetChanged()
        onQtyChanged()
    }

    fun getSelectedItems(): Map<Long, Int> = quantities.filterValues { it > 0 }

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
        b.tvChannelPrice.text = if (unitPrice != null) {
            Formatters.rupiah(unitPrice)
        } else {
            "Harga kanal belum diatur"
        }

        val stockText = "Tersedia: ${v.availableStock} (Fisik ${v.physicalStock} - Alokasi ${v.reservedStock})"
        b.tvStockHint.text = stockText
        b.tvStockHint.setTextColor(
            ContextCompat.getColor(
                ctx,
                if (v.availableStock <= 0 || qty > v.availableStock) R.color.bakery_error else R.color.bakery_text_secondary,
            ),
        )

        b.tvQuantity.text = qty.toString()
        b.btnMinus.isEnabled = qty > 0
        b.btnPlus.isEnabled = unitPrice != null

        b.btnMinus.setOnClickListener {
            val current = quantities[v.id] ?: 0
            if (current > 0) {
                quantities[v.id] = current - 1
                notifyItemChanged(holder.bindingAdapterPosition)
                onQtyChanged()
            }
        }

        b.btnPlus.setOnClickListener {
            val current = quantities[v.id] ?: 0
            quantities[v.id] = current + 1
            notifyItemChanged(holder.bindingAdapterPosition)
            onQtyChanged()
        }
    }

    override fun getItemCount(): Int = rows.size

    class VH(val binding: ItemOrderPickerBinding) : RecyclerView.ViewHolder(binding.root)
}
