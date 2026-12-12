package com.bombombakery.app.ui.inventory

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bombombakery.app.BombomApp
import com.bombombakery.app.R
import com.bombombakery.app.core.ui.showCapsule
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.core.util.simpleVmFactory
import com.bombombakery.app.data.repository.InventoryRepository
import com.bombombakery.app.databinding.FragmentInventoryBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class InventoryFragment : Fragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!

    private val app by lazy { requireActivity().application as BombomApp }
    private val viewModel: InventoryViewModel by viewModels {
        simpleVmFactory { InventoryViewModel(InventoryRepository(app.apiClient)) }
    }

    private val inventoryAdapter = InventoryAdapter(
        onRecordProduction = { variant ->
            ProductionBottomSheet.showProduction(requireContext(), variant) { qty, note ->
                viewModel.recordProduction(variant.id, qty, note)
            }
        },
        onAdjustStock = { variant ->
            ProductionBottomSheet.showAdjustStock(requireContext(), variant) { physical, note ->
                viewModel.adjustStock(variant.id, physical, note)
            }
        },
    )

    private val historyAdapter = StockHistoryAdapter()
    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvInventory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvInventory.adapter = inventoryAdapter

        binding.swipeRefresh.setOnRefreshListener { viewModel.load() }

        binding.chipGroupMode.setOnCheckedStateChangeListener { _, checkedIds ->
            val mode = if (checkedIds.firstOrNull() == R.id.chipHistory) {
                InventoryViewModel.Mode.HISTORY
            } else {
                InventoryViewModel.Mode.STOCK
            }
            binding.tilSearch.visibility =
                if (mode == InventoryViewModel.Mode.STOCK) View.VISIBLE else View.GONE
            if (mode == InventoryViewModel.Mode.HISTORY) {
                binding.tvLowStockAlert.visibility = View.GONE
            }
            binding.rvInventory.adapter =
                if (mode == InventoryViewModel.Mode.STOCK) inventoryAdapter else historyAdapter
            viewModel.setMode(mode)
        }

        binding.etSearch.doAfterTextChanged { text ->
            searchJob?.cancel()
            searchJob = viewLifecycleOwner.lifecycleScope.launch {
                delay(350)
                viewModel.setSearch(text?.toString().orEmpty())
            }
        }

        observeStates()
    }

    private fun observeStates() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.stockState.collect { state ->
                if (viewModel.mode.value != InventoryViewModel.Mode.STOCK) return@collect
                when (state) {
                    is UiState.Loading -> {
                        binding.swipeRefresh.isRefreshing = true
                        binding.tvErrorBanner.visibility = View.GONE
                    }
                    is UiState.Success -> {
                        binding.swipeRefresh.isRefreshing = false
                        binding.tvErrorBanner.visibility = View.GONE
                        inventoryAdapter.submitList(state.data)
                        val lowCount = state.data.count { it.isLowStock }
                        if (lowCount > 0) {
                            binding.tvLowStockAlert.visibility = View.VISIBLE
                            binding.tvLowStockAlert.text = "Perhatian: $lowCount varian stok menipis atau habis."
                        } else {
                            binding.tvLowStockAlert.visibility = View.GONE
                        }
                        binding.tvEmpty.text = "Tidak ada varian stok yang cocok."
                        binding.tvEmpty.visibility = if (state.data.isEmpty()) View.VISIBLE else View.GONE
                    }
                    is UiState.Error -> {
                        binding.swipeRefresh.isRefreshing = false
                        binding.tvErrorBanner.visibility = View.VISIBLE
                        binding.tvErrorBanner.text = state.message
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.historyState.collect { state ->
                if (viewModel.mode.value != InventoryViewModel.Mode.HISTORY) return@collect
                when (state) {
                    is UiState.Loading -> {
                        binding.swipeRefresh.isRefreshing = true
                        binding.tvErrorBanner.visibility = View.GONE
                    }
                    is UiState.Success -> {
                        binding.swipeRefresh.isRefreshing = false
                        binding.tvErrorBanner.visibility = View.GONE
                        historyAdapter.submitList(state.data)
                        binding.tvEmpty.text = "Belum ada riwayat mutasi stok."
                        binding.tvEmpty.visibility = if (state.data.isEmpty()) View.VISIBLE else View.GONE
                    }
                    is UiState.Error -> {
                        binding.swipeRefresh.isRefreshing = false
                        binding.tvErrorBanner.visibility = View.VISIBLE
                        binding.tvErrorBanner.text = state.message
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.feedback.collect { msg ->
                if (msg != null) {
                    showCapsule(msg)
                    viewModel.clearFeedback()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }
}
