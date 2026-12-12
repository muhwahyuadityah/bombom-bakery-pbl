package com.bombombakery.app.core.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.ColorStateList
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.bombombakery.app.R
import java.lang.ref.WeakReference

object CapsuleNotifier {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var activeViewRef: WeakReference<View>? = null
    private var dismissRunnable: Runnable? = null
    private val decelerate = DecelerateInterpolator(1.5f)

    fun show(context: Context, message: String, isError: Boolean = false) {
        val activity = findActivity(context) ?: return
        showInWindow(activity, activity.window, message, isError)
    }

    fun show(window: Window?, context: Context, message: String, isError: Boolean = false) {
        if (window != null) {
            showInWindow(context, window, message, isError)
        } else {
            show(context, message, isError)
        }
    }

    private fun showInWindow(context: Context, window: Window, message: String, isError: Boolean) {
        val activity = findActivity(context)
        if (activity != null && (activity.isFinishing || activity.isDestroyed)) return
        val decor = window.decorView as? ViewGroup ?: return

        removeCurrentImmediate(decor)

        val wrapper = LayoutInflater.from(context).inflate(R.layout.view_capsule_toast, decor, false)
        val capsule = wrapper.findViewById<View>(R.id.capsuleRoot)
        val tvMessage = wrapper.findViewById<TextView>(R.id.tvCapsuleMessage)
        tvMessage.text = message

        if (isError) {
            capsule.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(context, R.color.bakery_error),
            )
            tvMessage.setTextColor(ContextCompat.getColor(context, R.color.white))
        }

        val topInset = ViewCompat.getRootWindowInsets(decor)
            ?.getInsets(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.displayCutout())
            ?.top ?: 0

        val params = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL,
        ).apply {
            topMargin = topInset + dp(context, 10)
        }

        decor.addView(wrapper, params)
        activeViewRef = WeakReference(wrapper)

        val reduceMotion = MotionSupport.isReduceMotion(context)
        wrapper.alpha = 0f
        if (!reduceMotion) {
            wrapper.translationY = -dp(context, 24).toFloat()
        }
        wrapper.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(if (reduceMotion) 90L else 220L)
            .setInterpolator(decelerate)
            .start()

        val dismissAction = Runnable { dismiss(decor, wrapper, reduceMotion) }
        dismissRunnable = dismissAction
        mainHandler.postDelayed(dismissAction, 2600L)

        capsule.setOnClickListener {
            mainHandler.removeCallbacks(dismissAction)
            dismiss(decor, wrapper, reduceMotion)
        }
    }

    private fun dismiss(decor: ViewGroup, view: View, reduceMotion: Boolean) {
        if (view.parent == null) return
        view.animate()
            .alpha(0f)
            .translationY(if (reduceMotion) 0f else -dp(decor.context, 16).toFloat())
            .setDuration(if (reduceMotion) 80L else 180L)
            .withEndAction {
                decor.removeView(view)
                if (activeViewRef?.get() === view) {
                    activeViewRef = null
                }
            }
            .start()
    }

    private fun removeCurrentImmediate(decor: ViewGroup) {
        dismissRunnable?.let { mainHandler.removeCallbacks(it) }
        dismissRunnable = null
        activeViewRef?.get()?.let { old ->
            old.animate().cancel()
            decor.removeView(old)
        }
        activeViewRef = null
    }

    private tailrec fun findActivity(context: Context): Activity? = when (context) {
        is Activity -> context
        is ContextWrapper -> findActivity(context.baseContext)
        else -> null
    }

    private fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()
}

fun Activity.showCapsule(message: String, isError: Boolean = false) {
    CapsuleNotifier.show(this, message, isError)
}

fun Fragment.showCapsule(message: String, isError: Boolean = false) {
    activity?.let { CapsuleNotifier.show(it, message, isError) }
}
