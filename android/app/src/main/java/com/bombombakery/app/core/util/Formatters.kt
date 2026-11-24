package com.bombombakery.app.core.util

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.text.NumberFormat
import java.util.Locale

object Formatters {
    private val idrFormat = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))

    fun rupiah(amount: Int): String = "Rp ${idrFormat.format(amount)}"

    fun rupiah(amount: Long): String = "Rp ${idrFormat.format(amount)}"

    fun statusLabel(status: String): String = when (status) {
        "pending" -> "Menunggu"
        "confirmed" -> "Dikonfirmasi"
        "completed" -> "Selesai"
        "cancelled" -> "Dibatalkan"
        else -> status
    }

    fun paymentLabel(method: String): String = when (method) {
        "cash" -> "Tunai"
        "transfer" -> "Transfer"
        "qris" -> "QRIS"
        "platform" -> "Platform"
        else -> method
    }

    fun stockHistoryLabel(type: String): String = when (type) {
        "production_in" -> "Produksi Masuk"
        "order_reserved" -> "Alokasi Pesanan"
        "order_completed_out" -> "Pesanan Selesai"
        "reservation_released" -> "Lepas Alokasi"
        "adjustment" -> "Penyesuaian Manual"
        else -> type
    }

    fun parseError(error: Throwable): String {
        return when (error) {
            is HttpException -> {
                val raw = error.response()?.errorBody()?.string()
                if (!raw.isNullOrBlank()) {
                    try {
                        val json = JSONObject(raw)
                        val errors = json.optJSONObject("errors")
                        if (errors != null) {
                            val firstKey = errors.keys().asSequence().firstOrNull()
                            val firstArr = firstKey?.let { errors.optJSONArray(it) }
                            val firstMsg = firstArr?.optString(0)
                            if (!firstMsg.isNullOrBlank()) return firstMsg
                        }
                        val msg = json.optString("message")
                        if (msg.isNotBlank()) return msg
                    } catch (_: Exception) {
                        // Fall through to generic HTTP message
                    }
                }
                "Permintaan gagal (HTTP ${error.code()})"
            }
            is IOException -> "Gagal terhubung ke server. Periksa koneksi jaringan."
            else -> error.message ?: "Terjadi kesalahan."
        }
    }
}
