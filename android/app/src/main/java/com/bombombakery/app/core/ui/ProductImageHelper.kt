package com.bombombakery.app.core.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.ImageView
import androidx.core.content.ContextCompat
import coil3.load
import coil3.request.crossfade
import coil3.request.error
import coil3.request.placeholder
import com.bombombakery.app.R
import com.bombombakery.app.core.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ProductImageHelper {

    fun bindThumbnail(imageView: ImageView, apiBaseUrl: String, imageUrl: String?) {
        val resolved = Formatters.resolveMediaUrl(apiBaseUrl, imageUrl)
        if (resolved == null) {
            imageView.imageTintList = ContextCompat.getColorStateList(imageView.context, R.color.bakery_primary_dark)
            imageView.setPadding(dp(imageView.context, 10), dp(imageView.context, 10), dp(imageView.context, 10), dp(imageView.context, 10))
            imageView.setImageResource(R.drawable.ic_products)
            return
        }
        imageView.imageTintList = null
        imageView.setPadding(0, 0, 0, 0)
        imageView.load(resolved) {
            crossfade(true)
            placeholder(R.drawable.ic_products)
            error(R.drawable.ic_products)
        }
    }

    suspend fun toCompressedMultipart(context: Context, uri: Uri): MultipartBody.Part = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        val maxSide = max(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (maxSide / sample > 900) sample *= 2

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: error("Gagal membaca gambar terpilih.")

        val bytes = ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
            bitmap.recycle()
            out.toByteArray()
        }

        val body = bytes.toRequestBody("image/jpeg".toMediaType())
        MultipartBody.Part.createFormData("image", "product.jpg", body)
    }

    private fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()
}
