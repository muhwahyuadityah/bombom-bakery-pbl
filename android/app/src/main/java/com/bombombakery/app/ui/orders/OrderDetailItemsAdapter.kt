package com.bombombakery.app.ui.orders

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.data.model.OrderItemDto
import com.bombombakery.app.databinding.ItemOrderDetailRowBinding

class OrderDetailItemsAdapter : RecyclerView.Adapter<OrderDetailItemsAdapter.VH>() {

    private val items = mutableListOf<OrderItemDto>()

    fun submitList(newItems: List<OrderItemDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemOrderDetailRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val b = holder.binding
        b.tvItemName.text = "${item.productNameSnapshot} — ${item.variantNameSnapshot}"
        b.tvQtyPrice.text = "${item.quantity} x ${Formatters.rupiah(item.unitPrice)}"
        b.tvLineTotal.text = Formatters.rupiah(item.lineTotal)
    }

    override fun getItemCount(): Int = items.size

    class VH(val binding: ItemOrderDetailRowBinding) : RecyclerView.ViewHolder(binding.root)
}
