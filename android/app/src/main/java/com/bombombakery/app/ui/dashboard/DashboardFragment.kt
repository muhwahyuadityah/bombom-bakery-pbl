package com.bombombakery.app.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bombombakery.app.BombomApp
import com.bombombakery.app.R
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.core.util.simpleVmFactory
import com.bombombakery.app.data.repository.DashboardRepository
import com.bombombakery.app.databinding.FragmentDashboardBinding
import com.bombombakery.app.ui.main.MainActivity
import com.bombombakery.app.ui.orders.CreateOrderActivity
import com.bombombakery.app.ui.orders.OrderDetailActivity
import com.bombombakery.app.ui.orders.OrdersAdapter
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val app by lazy { requireActivity().application as BombomApp }
    private val viewModel: DashboardViewModel by viewModels {
        simpleVmFactory { DashboardViewModel(DashboardRepository(app.apiClient)) }
    }

    private val lowStockAdapter = LowStockAdapter()
    private val ordersAdapter = OrdersAdapter { order ->
        startActivity(
            Intent(requireContext(), OrderDetailActivity::class.java)
                .putExtra(OrderDetailActivity.EXTRA_ORDER_ID, order.id),
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.tvGreeting.text = "Halo, ${app.tokenManager.getUserName()}"
        binding.tvRoleSubtitle.text = if (app.tokenManager.isSuperadmin()) {
            "Peran: Superadmin (Pemilik)"
        } else {
            "Peran: Admin Operasional"
        }

        binding.rvLowStock.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLowStock.adapter = lowStockAdapter

        binding.rvRecentOrders.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecentOrders.adapter = ordersAdapter

        binding.btnQuickNewOrder.setOnClickListener {
            startActivity(Intent(requireContext(), CreateOrderActivity::class.java))
        }
        binding.btnQuickProduction.setOnClickListener {
            (activity as? MainActivity)?.selectTab(R.id.nav_inventory)
        }
        binding.swipeRefresh.setOnRefreshListener { viewModel.load() }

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
                        val d = state.data
                        binding.tvTodayOrders.text = d.todayOrdersCount.toString()
                        binding.tvActiveOrders.text = d.activeOrdersCount.toString()
                        binding.tvTodaySales.text = Formatters.rupiah(d.todaySalesAmount)

                        lowStockAdapter.submitList(d.lowStockVariants)
                        binding.tvEmptyLowStock.visibility =
                            if (d.lowStockVariants.isEmpty()) View.VISIBLE else View.GONE

                        ordersAdapter.submitList(d.recentOrders)
                        binding.tvEmptyRecentOrders.visibility =
                            if (d.recentOrders.isEmpty()) View.VISIBLE else View.GONE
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

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
