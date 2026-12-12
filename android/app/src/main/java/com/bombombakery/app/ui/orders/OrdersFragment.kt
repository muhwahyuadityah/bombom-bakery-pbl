package com.bombombakery.app.ui.orders

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bombombakery.app.BombomApp
import com.bombombakery.app.R
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.core.util.simpleVmFactory
import com.bombombakery.app.data.model.OrderDto
import com.bombombakery.app.data.repository.OrderRepository
import com.bombombakery.app.databinding.FragmentOrdersBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class OrdersFragment : Fragment() {

    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!

    private val app by lazy { requireActivity().application as BombomApp }
    private val viewModel: OrdersViewModel by viewModels {
        simpleVmFactory { OrdersViewModel(OrderRepository(app.apiClient)) }
    }

    private var selectedDatePrefix: String? = null
    private var latestOrders: List<OrderDto> = emptyList()

    private val ordersAdapter = OrdersAdapter { order ->
        startActivity(
            Intent(requireContext(), OrderDetailActivity::class.java)
                .putExtra(OrderDetailActivity.EXTRA_ORDER_ID, order.id),
        )
    }

    private val dateStripAdapter = DateStripAdapter { dateIso ->
        selectedDatePrefix = dateIso
        renderFilteredOrders()
    }

    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvDateStrip.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvDateStrip.adapter = dateStripAdapter

        binding.rvOrders.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrders.adapter = ordersAdapter

        binding.swipeRefresh.setOnRefreshListener { viewModel.load() }

        binding.chipGroupStatus.setOnCheckedStateChangeListener { _, checkedIds ->
            val status = when (checkedIds.firstOrNull()) {
                R.id.chipPending -> "pending"
                R.id.chipConfirmed -> "confirmed"
                R.id.chipCompleted -> "completed"
                R.id.chipCancelled -> "cancelled"
                else -> null
            }
            viewModel.setStatus(status)
        }

        binding.etSearch.doAfterTextChanged { text ->
            searchJob?.cancel()
            searchJob = viewLifecycleOwner.lifecycleScope.launch {
                delay(350)
                viewModel.setSearch(text?.toString().orEmpty())
            }
        }

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchJob?.cancel()
                viewModel.setSearch(binding.etSearch.text?.toString().orEmpty())
                true
            } else {
                false
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is UiState.Loading -> {
                        binding.swipeRefresh.isRefreshing = true
                        binding.tvErrorBanner.visibility = View.GONE
                    }
                    is UiState.Success -> {
                        binding.swipeRefresh.isRefreshing = false
                        binding.tvErrorBanner.visibility = View.GONE
                        latestOrders = state.data
                        renderFilteredOrders()
                    }
                    is UiState.Error -> {
                        binding.swipeRefresh.isRefreshing = false
                        binding.tvErrorBanner.visibility = View.VISIBLE
                        binding.tvErrorBanner.text = state.message
                    }
                }
            }
        }
    }

    private fun renderFilteredOrders() {
        val datePrefix = selectedDatePrefix
        val shown = if (datePrefix == null) {
            latestOrders
        } else {
            latestOrders.filter { it.createdAt?.startsWith(datePrefix) == true }
        }
        ordersAdapter.submitList(shown)
        binding.tvEmptyOrders.visibility = if (shown.isEmpty()) View.VISIBLE else View.GONE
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
