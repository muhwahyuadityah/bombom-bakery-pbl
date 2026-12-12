package com.bombombakery.app.ui.inventory

import android.content.Context
import android.view.LayoutInflater
import com.bombombakery.app.core.ui.CapsuleNotifier
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.databinding.DialogAdjustStockBinding
import com.bombombakery.app.databinding.DialogProductionBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

object ProductionBottomSheet {

    fun showProduction(
        context: Context,
        variant: ProductVariantDto,
        onSubmit: (quantity: Int, note: String?) -> Unit,
    ) {
        val dialog = BottomSheetDialog(context)
        val b = DialogProductionBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(b.root)

        val productName = variant.product?.name?.let { "$it — ${variant.name}" } ?: variant.name
        b.tvVariantTitle.text = "$productName (Fisik saat ini: ${variant.physicalStock})"

        fun addPreset(delta: Int) {
            val current = b.etQuantity.text?.toString()?.toIntOrNull() ?: 0
            b.etQuantity.setText((current + delta).toString())
        }

        b.btnPreset6.setOnClickListener { addPreset(6) }
        b.btnPreset12.setOnClickListener { addPreset(12) }
        b.btnPreset24.setOnClickListener { addPreset(24) }

        b.btnSave.setOnClickListener {
            val qty = b.etQuantity.text?.toString()?.trim()?.toIntOrNull()
            if (qty == null || qty <= 0) {
                CapsuleNotifier.show(dialog.window, context, "Masukkan jumlah produksi minimal 1.", isError = true)
                return@setOnClickListener
            }
            onSubmit(qty, b.etNote.text?.toString())
            dialog.dismiss()
        }

        dialog.show()
    }

    fun showAdjustStock(
        context: Context,
        variant: ProductVariantDto,
        onSubmit: (physicalStock: Int, note: String) -> Unit,
    ) {
        val dialog = BottomSheetDialog(context)
        val b = DialogAdjustStockBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(b.root)

        val productName = variant.product?.name?.let { "$it — ${variant.name}" } ?: variant.name
        b.tvVariantInfo.text =
            "$productName • Fisik: ${variant.physicalStock}, Alokasi: ${variant.reservedStock}"
        b.etPhysicalStock.setText(variant.physicalStock.toString())

        b.btnSave.setOnClickListener {
            val newPhysical = b.etPhysicalStock.text?.toString()?.trim()?.toIntOrNull()
            val note = b.etNote.text?.toString()?.trim().orEmpty()
            if (newPhysical == null || newPhysical < variant.reservedStock) {
                CapsuleNotifier.show(
                    dialog.window,
                    context,
                    "Stok fisik tidak boleh kurang dari stok dialokasikan (${variant.reservedStock}).",
                    isError = true,
                )
                return@setOnClickListener
            }
            if (note.isEmpty()) {
                CapsuleNotifier.show(dialog.window, context, "Alasan penyesuaian wajib diisi.", isError = true)
                return@setOnClickListener
            }
            onSubmit(newPhysical, note)
            dialog.dismiss()
        }

        dialog.show()
    }
}
