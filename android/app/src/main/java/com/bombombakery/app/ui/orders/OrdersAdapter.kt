package com.bombombakery.app.ui.orders

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.core.util.applyOrderStatusStyle
import com.bombombakery.app.data.model.OrderDto
import com.bombombakery.app.databinding.ItemOrderCardBinding

class OrdersAdapter(
    private val onClick: (OrderDto) -> Unit,
) : RecyclerView.Adapter<OrdersAdapter.VH>() {

    private val items = mutableListOf<OrderDto>()

    fun submitList(newItems: List<OrderDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemOrderCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val order = items[position]
        val b = holder.binding
        b.tvOrderNumber.text = order.orderNumber
        b.tvChannelBadge.text = order.channel?.name ?: "Kanal"
        b.tvStatusBadge.applyOrderStatusStyle(order.status)
        b.tvCustomer.text = order.customerName?.takeIf { it.isNotBlank() } ?: "Pelanggan Outlet"
        b.tvItemsSummary.text = when {
            order.items.isEmpty() -> "Tidak ada item"
            order.items.size == 1 -> {
                val first = order.items.first()
                "${first.quantity}x ${first.productNameSnapshot} (${first.variantNameSnapshot})"
            }
            else -> {
                val first = order.items.first()
                "${first.quantity}x ${first.productNameSnapshot} (+${order.items.size - 1} varian lainnya)"
            }
        }
        b.tvTotal.text = Formatters.rupiah(order.totalAmount)
        b.tvPayment.text = Formatters.paymentLabel(order.paymentMethod)
        b.root.setOnClickListener { onClick(order) }
    }

    override fun getItemCount(): Int = items.size

    class VH(val binding: ItemOrderCardBinding) : RecyclerView.ViewHolder(binding.root)
}
