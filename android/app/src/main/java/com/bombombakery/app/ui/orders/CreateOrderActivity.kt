package com.bombombakery.app.ui.orders

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bombombakery.app.BombomApp
import com.bombombakery.app.R
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.core.util.applySystemBarInsets
import com.bombombakery.app.core.util.simpleVmFactory
import com.bombombakery.app.data.model.SalesChannelDto
import com.bombombakery.app.data.repository.OrderRepository
import com.bombombakery.app.data.repository.ProductRepository
import com.bombombakery.app.databinding.ActivityCreateOrderBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class CreateOrderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateOrderBinding
    private val app by lazy { application as BombomApp }
    private val viewModel: CreateOrderViewModel by viewModels {
        simpleVmFactory {
            CreateOrderViewModel(
                ProductRepository(app.apiClient),
                OrderRepository(app.apiClient),
            )
        }
    }

    private var channels: List<SalesChannelDto> = emptyList()
    private var selectedChannelId: Long = 0L

    private val pickerAdapter = OrderPickerAdapter { updateSummary() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        binding.btnBack.setOnClickListener { finish() }
        binding.rvVariants.layoutManager = LinearLayoutManager(this)
        binding.rvVariants.adapter = pickerAdapter

        binding.btnSubmitOrder.setOnClickListener {
            val selectedItems = pickerAdapter.getSelectedItems()
            if (selectedChannelId == 0L) {
                showError("Kanal penjualan belum dimuat.")
                return@setOnClickListener
            }
            if (binding.switchConfirmImmediately.isChecked && pickerAdapter.hasInsufficientAvailableStock()) {
                showError("Stok tersedia tidak cukup untuk langsung konfirmasi. Matikan opsi langsung konfirmasi atau kurangi jumlah.")
                return@setOnClickListener
            }
            viewModel.submitOrder(
                channelId = selectedChannelId,
                customerName = binding.etCustomerName.text?.toString(),
                customerContact = binding.etCustomerContact.text?.toString(),
                paymentMethod = currentPaymentMethod(),
                notes = binding.etNotes.text?.toString(),
                confirmImmediately = binding.switchConfirmImmediately.isChecked,
                selectedItems = selectedItems,
            )
        }

        observeStates()
        viewModel.loadCatalog()
    }

    private fun observeStates() {
        lifecycleScope.launch {
            viewModel.catalogState.collect { state ->
                when (state) {
                    is UiState.Loading -> {
                        binding.progressLoad.visibility = View.VISIBLE
                        binding.tvError.visibility = View.GONE
                    }
                    is UiState.Success -> {
                        binding.progressLoad.visibility = View.GONE
                        channels = state.data.channels.filter { it.isActive }
                        renderChannelChips()

                        val rows = state.data.products.flatMap { product ->
                            product.variants
                                .filter { it.isActive }
                                .map { variant -> OrderPickerAdapter.PickerRow(product.name, variant) }
                        }
                        pickerAdapter.submitCatalog(rows, selectedChannelId)
                    }
                    is UiState.Error -> {
                        binding.progressLoad.visibility = View.GONE
                        showError(state.message)
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.submitState.collect { state ->
                when (state) {
                    null -> Unit
                    is UiState.Loading -> {
                        binding.btnSubmitOrder.isEnabled = false
                        binding.btnSubmitOrder.text = "Menyimpan..."
                        binding.tvError.visibility = View.GONE
                    }
                    is UiState.Success -> {
                        Toast.makeText(this@CreateOrderActivity, "Pesanan ${state.data.orderNumber} dibuat.", Toast.LENGTH_SHORT).show()
                        startActivity(
                            Intent(this@CreateOrderActivity, OrderDetailActivity::class.java)
                                .putExtra(OrderDetailActivity.EXTRA_ORDER_ID, state.data.id),
                        )
                        finish()
                    }
                    is UiState.Error -> {
                        binding.btnSubmitOrder.isEnabled = true
                        binding.btnSubmitOrder.text = "Simpan Pesanan"
                        showError(state.message)
                    }
                }
            }
        }
    }

    private fun renderChannelChips() {
        binding.chipGroupChannel.removeAllViews()
        if (channels.isEmpty()) return

        channels.forEachIndexed { index, channel ->
            val chip = Chip(this).apply {
                id = View.generateViewId()
                text = channel.name
                isCheckable = true
                tag = channel.id
                if (index == 0) {
                    isChecked = true
                    selectedChannelId = channel.id
                }
            }
            binding.chipGroupChannel.addView(chip)
        }

        binding.chipGroupChannel.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<Chip>(checkedId) ?: return@setOnCheckedStateChangeListener
            val channelId = chip.tag as? Long ?: return@setOnCheckedStateChangeListener
            selectedChannelId = channelId
            pickerAdapter.setChannel(channelId)
        }
    }

    private fun currentPaymentMethod(): String = when (binding.chipGroupPayment.checkedChipId) {
        R.id.chipPayTransfer -> "transfer"
        R.id.chipPayQris -> "qris"
        R.id.chipPayPlatform -> "platform"
        else -> "cash"
    }

    private fun updateSummary() {
        val (count, total) = pickerAdapter.computeTotal()
        binding.tvSelectedCount.text = "$count item dipilih"
        binding.tvTotalAmount.text = Formatters.rupiah(total)
    }

    private fun showError(message: String) {
        binding.tvError.visibility = View.VISIBLE
        binding.tvError.text = message
    }
}
