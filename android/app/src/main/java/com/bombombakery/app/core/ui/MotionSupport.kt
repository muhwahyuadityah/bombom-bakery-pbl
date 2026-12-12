package com.bombombakery.app.core.ui

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator

object MotionSupport {
    private val decelerate = DecelerateInterpolator(1.6f)

    fun isReduceMotion(context: Context): Boolean {
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
        }.getOrDefault(1f)
        return scale <= 0f
    }

    @SuppressLint("ClickableViewAccessibility")
    fun attachTactilePress(vararg views: View) {
        views.forEach { target ->
            target.setOnTouchListener { v, event ->
                if (!v.isEnabled || isReduceMotion(v.context)) return@setOnTouchListener false
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        v.animate()
                            .scaleX(0.96f)
                            .scaleY(0.96f)
                            .setDuration(100L)
                            .setInterpolator(decelerate)
                            .start()
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(140L)
                            .setInterpolator(decelerate)
                            .start()
                    }
                }
                false
            }
        }
    }
}
