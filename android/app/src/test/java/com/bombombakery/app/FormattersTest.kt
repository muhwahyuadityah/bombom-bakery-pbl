package com.bombombakery.app

import com.bombombakery.app.core.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun rupiahFormatsIndonesianCurrency() {
        assertEquals("Rp 35.000", Formatters.rupiah(35000))
        assertEquals("Rp 1.250.000", Formatters.rupiah(1250000L))
    }

    @Test
    fun statusLabelsMatchFourAllowedStatuses() {
        assertEquals("Menunggu", Formatters.statusLabel("pending"))
        assertEquals("Dikonfirmasi", Formatters.statusLabel("confirmed"))
        assertEquals("Selesai", Formatters.statusLabel("completed"))
        assertEquals("Dibatalkan", Formatters.statusLabel("cancelled"))
    }

    @Test
    fun paymentAndStockHistoryLabelsMapCleanly() {
        assertEquals("Tunai", Formatters.paymentLabel("cash"))
        assertEquals("QRIS", Formatters.paymentLabel("qris"))
        assertEquals("Produksi Masuk", Formatters.stockHistoryLabel("production_in"))
        assertEquals("Alokasi Pesanan", Formatters.stockHistoryLabel("order_reserved"))
    }
}
