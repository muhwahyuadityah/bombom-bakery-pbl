package com.bombombakery.app.ui.reports

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.data.model.ChannelSalesDto
import com.bombombakery.app.databinding.ItemChannelSalesBinding

class ChannelSalesAdapter : RecyclerView.Adapter<ChannelSalesAdapter.VH>() {

    private val items = mutableListOf<ChannelSalesDto>()

    fun submitList(newItems: List<ChannelSalesDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemChannelSalesBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.tvChannelName.text = item.channelName
        holder.binding.tvOrdersCount.text = "${item.ordersCount} pesanan selesai"
        holder.binding.tvChannelTotal.text = Formatters.rupiah(item.totalSales)
    }

    override fun getItemCount(): Int = items.size

    class VH(val binding: ItemChannelSalesBinding) : RecyclerView.ViewHolder(binding.root)
}
