package com.bombombakery.app.ui.products

import android.content.Context
import android.text.InputType
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import com.bombombakery.app.R
import com.bombombakery.app.core.ui.CapsuleNotifier
import com.bombombakery.app.data.model.ChannelPriceInput
import com.bombombakery.app.data.model.ProductDto
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.data.model.SalesChannelDto
import com.bombombakery.app.databinding.DialogAddProductBinding
import com.bombombakery.app.databinding.DialogAddVariantBinding
import com.bombombakery.app.databinding.DialogChannelPricesBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

object ChannelPriceBottomSheet {

    fun showAddProduct(
        context: Context,
        onSubmit: (name: String, category: String) -> Unit,
    ) {
        val dialog = BottomSheetDialog(context)
        val b = DialogAddProductBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(b.root)

        b.btnSave.setOnClickListener {
            val name = b.etProductName.text?.toString()?.trim().orEmpty()
            val cat = b.etCategory.text?.toString()?.trim().orEmpty()
            if (name.isEmpty() || cat.isEmpty()) {
                CapsuleNotifier.show(dialog.window, context, "Nama produk dan kategori wajib diisi.", isError = true)
                return@setOnClickListener
            }
            onSubmit(name, cat)
            dialog.dismiss()
        }

        dialog.show()
    }

    fun showAddVariant(
        context: Context,
        product: ProductDto,
        channels: List<SalesChannelDto>,
        onSubmit: (name: String, sku: String?, minStock: Int, prices: List<ChannelPriceInput>) -> Unit,
    ) {
        val dialog = BottomSheetDialog(context)
        val b = DialogAddVariantBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(b.root)

        b.tvDialogTitle.text = "Tambah Varian — ${product.name}"
        val priceFields = buildChannelInputs(context, b.llChannelPriceInputs, channels, emptyMap())

        b.btnSave.setOnClickListener {
            val name = b.etVariantName.text?.toString()?.trim().orEmpty()
            val sku = b.etSku.text?.toString()?.trim()
            val minStock = b.etMinStock.text?.toString()?.trim()?.toIntOrNull() ?: 5
            if (name.isEmpty()) {
                CapsuleNotifier.show(dialog.window, context, "Nama varian wajib diisi.", isError = true)
                return@setOnClickListener
            }
            val prices = collectPrices(priceFields) ?: run {
                CapsuleNotifier.show(dialog.window, context, "Isi angka harga valid untuk kanal yang diisi.", isError = true)
                return@setOnClickListener
            }
            onSubmit(name, sku, minStock, prices)
            dialog.dismiss()
        }

        dialog.show()
    }

    fun showEditPrices(
        context: Context,
        product: ProductDto,
        variant: ProductVariantDto,
        channels: List<SalesChannelDto>,
        onSubmit: (List<ChannelPriceInput>) -> Unit,
    ) {
        val dialog = BottomSheetDialog(context)
        val b = DialogChannelPricesBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(b.root)

        b.tvVariantTitle.text = "${product.name} — ${variant.name}"
        val existing = variant.channelPrices.associate { it.channelId to it.price }
        val priceFields = buildChannelInputs(context, b.llPriceFields, channels, existing)

        b.btnSave.setOnClickListener {
            val prices = collectPrices(priceFields) ?: run {
                CapsuleNotifier.show(dialog.window, context, "Harga harus berupa angka >= 0.", isError = true)
                return@setOnClickListener
            }
            if (prices.isEmpty()) {
                CapsuleNotifier.show(dialog.window, context, "Minimal 1 harga kanal wajib diisi.", isError = true)
                return@setOnClickListener
            }
            onSubmit(prices)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun buildChannelInputs(
        context: Context,
        container: LinearLayout,
        channels: List<SalesChannelDto>,
        existingPrices: Map<Long, Int>,
    ): Map<Long, TextInputEditText> {
        container.removeAllViews()
        val result = linkedMapOf<Long, TextInputEditText>()
        val topMarginPx = (10 * context.resources.displayMetrics.density).toInt()

        for (channel in channels) {
            val til = TextInputLayout(
                context,
                null,
                com.google.android.material.R.attr.textInputFilledStyle,
            ).apply {
                hint = "Harga ${channel.name} (Rp)"
                boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_FILLED
                boxBackgroundColor = context.getColor(R.color.bakery_surface_low)
                boxStrokeWidth = 0
                setBoxCornerRadii(36f, 36f, 36f, 36f)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply { topMargin = topMarginPx }
            }
            val et = TextInputEditText(til.context).apply {
                inputType = InputType.TYPE_CLASS_NUMBER
                existingPrices[channel.id]?.let { setText(it.toString()) }
            }
            til.addView(et)
            container.addView(til)
            result[channel.id] = et
        }
        return result
    }

    private fun collectPrices(fields: Map<Long, TextInputEditText>): List<ChannelPriceInput>? {
        val list = mutableListOf<ChannelPriceInput>()
        for ((channelId, et) in fields) {
            val raw = et.text?.toString()?.trim().orEmpty()
            if (raw.isEmpty()) continue
            val price = raw.toIntOrNull() ?: return null
            if (price < 0) return null
            list.add(ChannelPriceInput(channelId, price))
        }
        return list
    }
}
