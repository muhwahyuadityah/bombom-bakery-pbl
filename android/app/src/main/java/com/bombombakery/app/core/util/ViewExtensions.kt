package com.bombombakery.app.core.util

import android.content.res.ColorStateList
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.bombombakery.app.R

fun View.applySystemBarInsets(applyBottom: Boolean = true) {
    val startLeft = paddingLeft
    val startTop = paddingTop
    val startRight = paddingRight
    val startBottom = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout() or
                WindowInsetsCompat.Type.ime(),
        )
        view.setPadding(
            startLeft + bars.left,
            startTop + bars.top,
            startRight + bars.right,
            startBottom + if (applyBottom) bars.bottom else 0,
        )
        insets
    }
}

inline fun <reified VM : ViewModel> simpleVmFactory(crossinline creator: () -> VM): ViewModelProvider.Factory {
    return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
    }
}

fun TextView.applyOrderStatusStyle(status: String) {
    text = Formatters.statusLabel(status)
    val (bgRes, textRes) = when (status) {
        "pending" -> R.color.bakery_warning_bg to R.color.bakery_warning
        "confirmed" -> R.color.bakery_info_bg to R.color.bakery_info
        "completed" -> R.color.bakery_success_bg to R.color.bakery_success
        "cancelled" -> R.color.bakery_error_bg to R.color.bakery_error
        else -> R.color.bakery_surface_container to R.color.bakery_text_secondary
    }
    backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, bgRes))
    setTextColor(ContextCompat.getColor(context, textRes))
}
