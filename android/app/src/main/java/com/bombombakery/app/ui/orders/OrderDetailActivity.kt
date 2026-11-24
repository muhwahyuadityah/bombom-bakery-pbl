package com.bombombakery.app.ui.orders

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bombombakery.app.BombomApp
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.core.util.applyOrderStatusStyle
import com.bombombakery.app.core.util.applySystemBarInsets
import com.bombombakery.app.core.util.simpleVmFactory
import com.bombombakery.app.data.model.OrderDto
import com.bombombakery.app.data.repository.OrderRepository
import com.bombombakery.app.databinding.ActivityOrderDetailBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class OrderDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ORDER_ID = "extra_order_id"
    }

    private lateinit var binding: ActivityOrderDetailBinding
    private val app by lazy { application as BombomApp }
    private val viewModel: OrderDetailViewModel by viewModels {
        simpleVmFactory { OrderDetailViewModel(OrderRepository(app.apiClient)) }
    }

    private val itemsAdapter = OrderDetailItemsAdapter()
    private var orderId: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        orderId = intent.getLongExtra(EXTRA_ORDER_ID, 0L)
        if (orderId <= 0L) {
            finish()
            return
        }

        binding.btnBack.setOnClickListener { finish() }
        binding.rvItems.layoutManager = LinearLayoutManager(this)
        binding.rvItems.adapter = itemsAdapter

        lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is UiState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.tvError.visibility = View.GONE
                    }
                    is UiState.Success -> {
                        binding.progressBar.visibility = View.GONE
                        binding.tvError.visibility = View.GONE
                        binding.contentScroll.visibility = View.VISIBLE
                        bindOrder(state.data)
                    }
                    is UiState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.tvError.visibility = View.VISIBLE
                        binding.tvError.text = state.message
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.actionMessage.collect { msg ->
                if (msg != null) {
                    Toast.makeText(this@OrderDetailActivity, msg, Toast.LENGTH_SHORT).show()
                    viewModel.clearMessage()
                }
            }
        }

        viewModel.load(orderId)
    }

    private fun bindOrder(order: OrderDto) {
        binding.tvTitleOrderNumber.text = order.orderNumber
        binding.tvStatusBadge.applyOrderStatusStyle(order.status)

        binding.tvStockStateBanner.text = when {
            order.stockDeducted -> "Status Stok: Stok fisik sudah dipotong saat pesanan selesai."
            order.stockAllocated -> "Status Stok: Stok telah dialokasikan (reserved) untuk pesanan ini."
            order.status == "cancelled" -> "Status Stok: Pesanan dibatalkan; tidak ada alokasi stok aktif."
            else -> "Status Stok: Menunggu konfirmasi (stok belum dialokasikan)."
        }

        val customer = order.customerName?.takeIf { it.isNotBlank() } ?: "Pelanggan Outlet"
        val contact = order.customerContact?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
        binding.tvCustomer.text = "$customer$contact"

        val channelName = order.channel?.name ?: "Kanal"
        val payLabel = Formatters.paymentLabel(order.paymentMethod)
        val creatorName = order.creator?.name?.let { " • Dicatat oleh $it" } ?: ""
        binding.tvMeta.text = "$channelName • $payLabel$creatorName"

        if (!order.notes.isNullOrBlank()) {
            binding.tvNotes.visibility = View.VISIBLE
            binding.tvNotes.text = "Catatan: ${order.notes}"
        } else {
            binding.tvNotes.visibility = View.GONE
        }

        itemsAdapter.submitList(order.items)
        binding.tvTotalAmount.text = Formatters.rupiah(order.totalAmount)

        when (order.status) {
            "pending" -> {
                binding.layoutActions.visibility = View.VISIBLE
                binding.btnPrimaryAction.text = "Konfirmasi & Alokasi Stok"
                binding.btnPrimaryAction.setOnClickListener {
                    confirmDialog(
                        title = "Konfirmasi Pesanan?",
                        message = "Stok produk akan dialokasikan (reserved) untuk ${order.orderNumber}.",
                    ) { viewModel.confirm(order.id) }
                }
                binding.btnCancelOrder.text = "Batalkan Pesanan"
                binding.btnCancelOrder.setOnClickListener {
                    confirmDialog(
                        title = "Batalkan Pesanan?",
                        message = "Pesanan ${order.orderNumber} akan ditandai dibatalkan.",
                    ) { viewModel.cancel(order.id) }
                }
            }
            "confirmed" -> {
                binding.layoutActions.visibility = View.VISIBLE
                binding.btnPrimaryAction.text = "Selesaikan Pesanan (Potong Stok)"
                binding.btnPrimaryAction.setOnClickListener {
                    confirmDialog(
                        title = "Selesaikan Pesanan?",
                        message = "Stok fisik akan dipotong permanen dan alokasi dilepas.",
                    ) { viewModel.complete(order.id) }
                }
                binding.btnCancelOrder.text = "Batalkan & Lepas Alokasi"
                binding.btnCancelOrder.setOnClickListener {
                    confirmDialog(
                        title = "Batalkan Pesanan?",
                        message = "Alokasi stok untuk ${order.orderNumber} akan dilepas kembali ke stok tersedia.",
                    ) { viewModel.cancel(order.id) }
                }
            }
            else -> binding.layoutActions.visibility = View.GONE
        }
    }

    private fun confirmDialog(title: String, message: String, onConfirm: () -> Unit) {
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya, Lanjutkan") { _, _ -> onConfirm() }
            .show()
    }
}
