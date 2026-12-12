package com.bombombakery.app.ui.orders

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.R
import com.bombombakery.app.core.ui.ProductImageHelper
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.databinding.BottomSheetMenuPickerBinding
import com.bombombakery.app.databinding.ItemMenuPickerPopupBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip

object MenuPickerBottomSheet {

    fun show(
        context: Context,
        apiBaseUrl: String,
        allRows: List<OrderPickerAdapter.PickerRow>,
        selectedChannelId: Long,
        currentQuantities: () -> Map<Long, Int>,
        onAddRow: (OrderPickerAdapter.PickerRow) -> Unit,
    ) {
        val dialog = BottomSheetDialog(context)
        val binding = BottomSheetMenuPickerBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)

        var selectedCategory = "Semua"
        var searchQuery = ""

        val popupAdapter = PopupMenuAdapter(
            apiBaseUrl = apiBaseUrl,
            selectedChannelId = selectedChannelId,
            currentQuantities = currentQuantities,
            onAddRow = onAddRow,
        )
        binding.rvPopupMenu.layoutManager = LinearLayoutManager(context)
        binding.rvPopupMenu.adapter = popupAdapter

        fun applyFilter() {
            val q = searchQuery.lowercase()
            val filtered = allRows
                .filter { row ->
                    val matchQuery = q.isEmpty() ||
                        row.variant.name.lowercase().contains(q) ||
                        row.productName.lowercase().contains(q) ||
                        row.category.lowercase().contains(q)
                    val matchCat = selectedCategory == "Semua" || row.category == selectedCategory
                    matchQuery && matchCat
                }
                .sortedByDescending { it.variant.availableStock > 0 }
            popupAdapter.submitList(filtered)
        }

        val categories = listOf("Semua") + allRows.mapNotNull {
            it.category.takeIf(String::isNotBlank)
        }.distinct()

        val chipContext = ContextThemeWrapper(context, R.style.Widget_Bombom_Chip)
        categories.forEachIndexed { index, cat ->
            val chip = Chip(chipContext).apply {
                id = View.generateViewId()
                text = cat
                isCheckable = true
                tag = cat
                isChecked = index == 0
            }
            binding.chipGroupCategory.addView(chip)
        }

        binding.chipGroupCategory.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<Chip>(checkedId) ?: return@setOnCheckedStateChangeListener
            selectedCategory = (chip.tag as? String) ?: "Semua"
            applyFilter()
        }

        binding.etSearchMenu.doAfterTextChanged { text ->
            searchQuery = text?.toString().orEmpty().trim()
            applyFilter()
        }

        binding.btnDone.setOnClickListener { dialog.dismiss() }
        applyFilter()
        dialog.show()
    }

    private class PopupMenuAdapter(
        private val apiBaseUrl: String,
        private val selectedChannelId: Long,
        private val currentQuantities: () -> Map<Long, Int>,
        private val onAddRow: (OrderPickerAdapter.PickerRow) -> Unit,
    ) : RecyclerView.Adapter<PopupMenuAdapter.VH>() {

        private val items = mutableListOf<OrderPickerAdapter.PickerRow>()

        fun submitList(newItems: List<OrderPickerAdapter.PickerRow>) {
            items.clear()
            items.addAll(newItems)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val binding = ItemMenuPickerPopupBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false,
            )
            return VH(binding)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val row = items[position]
            val v = row.variant
            val b = holder.binding
            val ctx = b.root.context
            val unitPrice = v.channelPrices.firstOrNull { it.channelId == selectedChannelId }?.price
            val outOfStock = v.availableStock <= 0
            val inCartQty = currentQuantities()[v.id] ?: 0

            b.tvName.text = "${row.productName} — ${v.name}"
            ProductImageHelper.bindThumbnail(b.ivPhoto, apiBaseUrl, v.imageUrl ?: row.productImageUrl)
            b.tvPrice.text = unitPrice?.let(Formatters::rupiah) ?: "Harga kanal belum diatur"

            b.tvStock.text = if (outOfStock) "Habis" else "Tersedia ${v.availableStock} pcs"
            b.tvStock.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(ctx, if (outOfStock) R.color.bakery_error_bg else R.color.bakery_surface_low),
            )
            b.tvStock.setTextColor(
                ContextCompat.getColor(ctx, if (outOfStock) R.color.bakery_error else R.color.bakery_text_secondary),
            )

            b.btnAdd.isEnabled = !outOfStock && unitPrice != null
            b.btnAdd.alpha = if (outOfStock) 0.55f else 1f
            b.btnAdd.text = when {
                outOfStock -> "Habis"
                inCartQty > 0 -> "Di Keranjang ($inCartQty) +"
                else -> "+ Tambah"
            }

            b.btnAdd.setOnClickListener {
                onAddRow(row)
                val pos = holder.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) notifyItemChanged(pos)
            }
        }

        override fun getItemCount(): Int = items.size

        class VH(val binding: ItemMenuPickerPopupBinding) : RecyclerView.ViewHolder(binding.root)
    }
}
