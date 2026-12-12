package com.bombombakery.app.ui.orders

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.R
import com.bombombakery.app.core.ui.MotionSupport
import com.bombombakery.app.databinding.ItemDatePillBinding
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class DateStripAdapter(
    private val onDateSelected: (String?) -> Unit,
) : RecyclerView.Adapter<DateStripAdapter.VH>() {

    data class DatePill(
        val isoDate: String?,
        val dayLabel: String,
        val numberLabel: String,
    )

    private val pills: List<DatePill> = buildList {
        add(DatePill(null, "ALL", "∞"))
        val localeId = Locale.forLanguageTag("id-ID")
        val today = LocalDate.now()
        for (offset in 0L..6L) {
            val d = today.minusDays(offset)
            val shortDay = d.dayOfWeek.getDisplayName(TextStyle.SHORT, localeId)
                .replace(".", "")
                .uppercase(localeId)
                .take(3)
            add(DatePill(d.toString(), shortDay, d.dayOfMonth.toString()))
        }
    }

    private var selectedIndex = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemDatePillBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = pills[position]
        val b = holder.binding
        val ctx = b.root.context
        val selected = position == selectedIndex

        b.tvDayLabel.text = item.dayLabel
        b.tvDateNumber.text = item.numberLabel

        b.datePillRoot.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(ctx, if (selected) R.color.bakery_espresso else R.color.bakery_surface),
        )
        b.tvDayLabel.setTextColor(
            ContextCompat.getColor(ctx, if (selected) R.color.bakery_espresso_subtext else R.color.bakery_text_secondary),
        )
        b.tvDateNumber.setTextColor(
            ContextCompat.getColor(ctx, if (selected) R.color.bakery_secondary else R.color.bakery_text_primary),
        )

        MotionSupport.attachTactilePress(b.datePillRoot)
        b.datePillRoot.setOnClickListener {
            val idx = holder.bindingAdapterPosition
            if (idx == RecyclerView.NO_POSITION || idx == selectedIndex) return@setOnClickListener
            val prev = selectedIndex
            selectedIndex = idx
            notifyItemChanged(prev)
            notifyItemChanged(idx)
            onDateSelected(pills[idx].isoDate)
        }
    }

    override fun getItemCount(): Int = pills.size

    class VH(val binding: ItemDatePillBinding) : RecyclerView.ViewHolder(binding.root)
}
