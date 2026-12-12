package com.bombombakery.app.ui.settings

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.R
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.data.model.AuditLogDto
import com.bombombakery.app.databinding.ItemAuditLogBinding

class AuditLogsAdapter : RecyclerView.Adapter<AuditLogsAdapter.VH>() {

    private val items = mutableListOf<AuditLogDto>()

    fun submitList(newItems: List<AuditLogDto>) {
        items.clear()
        items.addAll(newItems.take(15))
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemAuditLogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val b = holder.binding
        val ctx = b.root.context

        b.tvAuditEvent.text = Formatters.auditEventLabel(item.event)
        b.tvAuditTime.text = Formatters.shortTimestamp(item.createdAt)
        b.tvAuditActor.text = item.email?.takeIf { it.isNotBlank() } ?: "Anonim / Sistem"

        val metaParts = buildList {
            item.path?.takeIf { it.isNotBlank() }?.let { add("/$it") }
            item.ipAddress?.takeIf { it.isNotBlank() }?.let { add("IP $it") }
        }
        b.tvAuditMeta.text = metaParts.joinToString(" • ").ifEmpty { "-" }

        val (fgRes, bgRes) = when (item.event) {
            "access_denied", "login_failed", "firebase_login_failed",
            "firebase_login_unregistered", "login_blocked_inactive", "password_login_disabled",
            -> R.color.bakery_error to R.color.bakery_error_bg

            "price_updated", "stock_adjusted", "order_cancelled",
            "product_deleted", "variant_deleted", "user_created", "user_updated",
            -> R.color.bakery_warning to R.color.bakery_warning_bg

            "firebase_login_success", "login_success" -> R.color.bakery_success to R.color.bakery_success_bg
            else -> R.color.bakery_info to R.color.bakery_info_bg
        }

        b.tvAuditEvent.setTextColor(ContextCompat.getColor(ctx, fgRes))
        b.tvAuditEvent.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, bgRes))
    }

    override fun getItemCount(): Int = items.size

    class VH(val binding: ItemAuditLogBinding) : RecyclerView.ViewHolder(binding.root)
}
