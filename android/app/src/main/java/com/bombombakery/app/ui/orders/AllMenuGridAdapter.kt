package com.bombombakery.app.ui.orders

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.R
import com.bombombakery.app.core.ui.MotionSupport
import com.bombombakery.app.core.ui.ProductImageHelper
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.data.model.ojolPrice
import com.bombombakery.app.data.model.outletPrice
import com.bombombakery.app.databinding.ItemAllMenuCardBinding

class AllMenuGridAdapter(
    private val apiBaseUrl: String,
    private val onSelect: (ProductVariantDto) -> Unit,
) : RecyclerView.Adapter<AllMenuGridAdapter.VH>() {

    private val items = mutableListOf<ProductVariantDto>()

    fun submitList(variants: List<ProductVariantDto>) {
        items.clear()
        items.addAll(variants)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemAllMenuCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val b = holder.binding
        val ctx = b.root.context
        val isOutOfStock = item.availableStock <= 0

        ProductImageHelper.bindThumbnail(
            b.ivVariantPhoto,
            apiBaseUrl,
            item.imageUrl ?: item.product?.imageUrl,
        )
        b.tvVariantName.text = item.name
        val cat = item.product?.category.orEmpty()
        b.tvCategory.text = if (item.soldCount > 0) {
            "$cat • Terjual ${item.soldCount}"
        } else {
            cat
        }

        if (isOutOfStock) {
            b.tvStockPill.text = "Habis"
            b.tvStockPill.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(ctx, R.color.bakery_error_bg),
            )
            b.tvStockPill.setTextColor(ContextCompat.getColor(ctx, R.color.bakery_error))
            b.ivLockBadge.visibility = View.VISIBLE
            b.root.alpha = 0.62f
            b.root.isEnabled = false
            b.root.isClickable = false
            b.root.setOnClickListener(null)
        } else {
            b.tvStockPill.text = "${item.availableStock} pcs"
            b.tvStockPill.backgroundTintList = null
            b.tvStockPill.setTextColor(ContextCompat.getColor(ctx, R.color.bakery_espresso))
            b.ivLockBadge.visibility = View.GONE
            b.root.alpha = 1f
            b.root.isEnabled = true
            b.root.isClickable = true
            MotionSupport.attachTactilePress(b.root)
            b.root.setOnClickListener { onSelect(item) }
        }

        val outlet = item.outletPrice()
        b.tvOutletPrice.text = if (outlet != null) "Outlet ${Formatters.rupiah(outlet)}" else "Belum ada harga"

        val ojol = item.ojolPrice()
        if (ojol != null) {
            b.tvOjolPrice.visibility = View.VISIBLE
            b.tvOjolPrice.text = "Ojol ${Formatters.rupiah(ojol)}"
        } else {
            b.tvOjolPrice.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = items.size

    class VH(val binding: ItemAllMenuCardBinding) : RecyclerView.ViewHolder(binding.root)
}
