package com.bombombakery.app.ui.products

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.core.ui.ProductImageHelper
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.data.model.ProductDto
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.data.model.ojolPrice
import com.bombombakery.app.data.model.outletPrice
import com.bombombakery.app.databinding.ItemProductVariantRowBinding

class ProductVariantsHorizontalAdapter(
    private val apiBaseUrl: String,
    private val onPickVariantPhoto: (ProductVariantDto) -> Unit,
    private val onToggleVariant: (ProductVariantDto, Boolean) -> Unit,
    private val onEditPrices: (ProductDto, ProductVariantDto) -> Unit,
    private val onDeleteVariant: (ProductVariantDto) -> Unit,
) : RecyclerView.Adapter<ProductVariantsHorizontalAdapter.VH>() {

    private lateinit var product: ProductDto
    private var variants: List<ProductVariantDto> = emptyList()

    fun submit(parentProduct: ProductDto) {
        product = parentProduct
        variants = parentProduct.variants.sortedByDescending { it.isActive }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemProductVariantRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val variant = variants[position]
        val b = holder.binding

        b.tvVariantName.text = variant.name
        b.tvStockBrief.text = "Stok ${variant.availableStock}"
        b.root.alpha = if (variant.isActive) 1f else 0.65f

        ProductImageHelper.bindThumbnail(
            b.ivVariantPhoto,
            apiBaseUrl,
            variant.imageUrl ?: product.imageUrl,
        )
        b.ivVariantPhoto.setOnClickListener { onPickVariantPhoto(variant) }

        b.switchVariantActive.setOnCheckedChangeListener(null)
        b.switchVariantActive.isChecked = variant.isActive
        b.switchVariantActive.setOnCheckedChangeListener { _, isChecked ->
            onToggleVariant(variant, isChecked)
        }

        val outlet = variant.outletPrice()
        val ojol = variant.ojolPrice()
        b.tvChannelPricesSummary.text = when {
            outlet != null && ojol != null ->
                "Outlet ${Formatters.rupiah(outlet)}\nOjol ${Formatters.rupiah(ojol)}"
            outlet != null ->
                "Outlet ${Formatters.rupiah(outlet)}"
            else -> "Harga belum diatur"
        }

        b.btnEditPrices.setOnClickListener { onEditPrices(product, variant) }
        b.btnDeleteVariant.setOnClickListener { onDeleteVariant(variant) }
    }

    override fun getItemCount(): Int = variants.size

    class VH(val binding: ItemProductVariantRowBinding) : RecyclerView.ViewHolder(binding.root)
}
