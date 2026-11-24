package com.bombombakery.app.ui.reports

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.data.model.ExpenseDto
import com.bombombakery.app.databinding.ItemExpenseCardBinding

class ExpenseAdapter : RecyclerView.Adapter<ExpenseAdapter.VH>() {

    private val items = mutableListOf<ExpenseDto>()

    fun submitList(newItems: List<ExpenseDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemExpenseCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val e = items[position]
        val b = holder.binding
        b.tvCategoryBadge.text = e.category
        b.tvAmount.text = Formatters.rupiah(e.amount)
        b.tvDescription.text = e.description
        val by = e.creator?.name?.let { " • Oleh $it" } ?: ""
        b.tvDateMeta.text = "${e.expenseDate}$by"
    }

    override fun getItemCount(): Int = items.size

    class VH(val binding: ItemExpenseCardBinding) : RecyclerView.ViewHolder(binding.root)
}
