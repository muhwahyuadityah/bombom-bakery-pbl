package com.bombombakery.app.ui.products

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.core.ui.ProductImageHelper
import com.bombombakery.app.data.model.ProductDto
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.databinding.ItemProductCardBinding

class ProductsAdapter(
    private val apiBaseUrl: String,
    private val onPickPhoto: (ProductDto) -> Unit,
    private val onPickVariantPhoto: (ProductVariantDto) -> Unit,
    private val onToggleProduct: (ProductDto, Boolean) -> Unit,
    private val onDeleteProduct: (ProductDto) -> Unit,
    private val onAddVariant: (ProductDto) -> Unit,
    private val onToggleVariant: (ProductVariantDto, Boolean) -> Unit,
    private val onEditPrices: (ProductDto, ProductVariantDto) -> Unit,
    private val onDeleteVariant: (ProductVariantDto) -> Unit,
) : RecyclerView.Adapter<ProductsAdapter.VH>() {

    private val items = mutableListOf<ProductDto>()
    private val sharedPool = RecyclerView.RecycledViewPool()

    fun submitList(newItems: List<ProductDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemProductCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        binding.rvVariantsHorizontal.setRecycledViewPool(sharedPool)
        binding.rvVariantsHorizontal.layoutManager =
            LinearLayoutManager(parent.context, LinearLayoutManager.HORIZONTAL, false)
        return VH(
            binding,
            ProductVariantsHorizontalAdapter(
                apiBaseUrl = apiBaseUrl,
                onPickVariantPhoto = onPickVariantPhoto,
                onToggleVariant = onToggleVariant,
                onEditPrices = onEditPrices,
                onDeleteVariant = onDeleteVariant,
            ),
        )
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val product = items[position]
        val b = holder.binding

        b.tvProductName.text = product.name
        b.tvCategoryBadge.text = product.category
        ProductImageHelper.bindThumbnail(b.ivProductPhoto, apiBaseUrl, product.imageUrl)
        b.ivProductPhoto.setOnClickListener { onPickPhoto(product) }

        b.switchProductActive.setOnCheckedChangeListener(null)
        b.switchProductActive.isChecked = product.isActive
        b.switchProductActive.setOnCheckedChangeListener { _, isChecked ->
            onToggleProduct(product, isChecked)
        }
        b.btnDeleteProduct.setOnClickListener { onDeleteProduct(product) }

        b.btnAddVariant.setOnClickListener { onAddVariant(product) }
        holder.variantAdapter.submit(product)
    }

    override fun getItemCount(): Int = items.size

    class VH(
        val binding: ItemProductCardBinding,
        val variantAdapter: ProductVariantsHorizontalAdapter,
    ) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.rvVariantsHorizontal.adapter = variantAdapter
        }
    }
}
