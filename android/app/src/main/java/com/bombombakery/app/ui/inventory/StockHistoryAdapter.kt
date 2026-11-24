package com.bombombakery.app.ui.inventory

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.R
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.data.model.StockHistoryDto
import com.bombombakery.app.databinding.ItemStockHistoryBinding

class StockHistoryAdapter : RecyclerView.Adapter<StockHistoryAdapter.VH>() {

    private val items = mutableListOf<StockHistoryDto>()

    fun submitList(newItems: List<StockHistoryDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemStockHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val h = items[position]
        val b = holder.binding
        val ctx = b.root.context

        b.tvHistoryType.text = Formatters.stockHistoryLabel(h.type)
        val prefix = if (h.quantityChange > 0) "+" else ""
        b.tvQuantityChange.text = "$prefix${h.quantityChange}"
        b.tvQuantityChange.setTextColor(
            ContextCompat.getColor(
                ctx,
                when {
                    h.quantityChange > 0 -> R.color.bakery_success
                    h.quantityChange < 0 -> R.color.bakery_error
                    else -> R.color.bakery_text_secondary
                },
            ),
        )

        val productPrefix = h.variant?.product?.name?.let { "$it — " } ?: ""
        b.tvVariantName.text = "$productPrefix${h.variant?.name ?: "Varian #${h.variantId}"}"
        b.tvSnapshots.text =
            "Fisik: ${h.physicalBefore} → ${h.physicalAfter} • Alokasi: ${h.reservedBefore} → ${h.reservedAfter}"

        val note = h.note?.takeIf { it.isNotBlank() } ?: "-"
        val by = h.creator?.name?.let { " • Oleh $it" } ?: ""
        b.tvNoteMeta.text = "$note$by"
    }

    override fun getItemCount(): Int = items.size

    class VH(val binding: ItemStockHistoryBinding) : RecyclerView.ViewHolder(binding.root)
}
