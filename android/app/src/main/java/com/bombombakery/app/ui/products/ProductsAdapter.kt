package com.bombombakery.app.ui.products

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.data.model.ProductDto
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.databinding.ItemProductCardBinding
import com.bombombakery.app.databinding.ItemProductVariantRowBinding

class ProductsAdapter(
    private val onToggleProduct: (ProductDto, Boolean) -> Unit,
    private val onAddVariant: (ProductDto) -> Unit,
    private val onToggleVariant: (ProductVariantDto, Boolean) -> Unit,
    private val onEditPrices: (ProductDto, ProductVariantDto) -> Unit,
) : RecyclerView.Adapter<ProductsAdapter.VH>() {

    private val items = mutableListOf<ProductDto>()

    fun submitList(newItems: List<ProductDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemProductCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val product = items[position]
        val b = holder.binding
        val inflater = LayoutInflater.from(b.root.context)

        b.tvProductName.text = product.name
        b.tvCategoryBadge.text = product.category

        b.switchProductActive.setOnCheckedChangeListener(null)
        b.switchProductActive.isChecked = product.isActive
        b.switchProductActive.setOnCheckedChangeListener { _, isChecked ->
            onToggleProduct(product, isChecked)
        }

        b.btnAddVariant.setOnClickListener { onAddVariant(product) }

        b.llVariants.removeAllViews()
        for (variant in product.variants) {
            val rowBinding = ItemProductVariantRowBinding.inflate(inflater, b.llVariants, false)
            rowBinding.tvVariantName.text = variant.name
            rowBinding.tvStockBrief.text =
                "Tersedia: ${variant.availableStock} • Fisik: ${variant.physicalStock} • Alokasi: ${variant.reservedStock}"

            rowBinding.switchVariantActive.setOnCheckedChangeListener(null)
            rowBinding.switchVariantActive.isChecked = variant.isActive
            rowBinding.switchVariantActive.setOnCheckedChangeListener { _, isChecked ->
                onToggleVariant(variant, isChecked)
            }

            val pricesText = variant.channelPrices.joinToString(" • ") { cp ->
                val chName = cp.channel?.name ?: "Kanal #${cp.channelId}"
                "$chName: ${Formatters.rupiah(cp.price)}"
            }.ifEmpty { "Belum ada harga kanal" }
            rowBinding.tvChannelPricesSummary.text = pricesText

            rowBinding.btnEditPrices.setOnClickListener { onEditPrices(product, variant) }
            b.llVariants.addView(rowBinding.root)
        }
    }

    override fun getItemCount(): Int = items.size

    class VH(val binding: ItemProductCardBinding) : RecyclerView.ViewHolder(binding.root)
}
