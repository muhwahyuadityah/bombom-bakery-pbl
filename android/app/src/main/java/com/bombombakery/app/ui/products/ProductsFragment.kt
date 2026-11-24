package com.bombombakery.app.ui.products

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bombombakery.app.BombomApp
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.core.util.simpleVmFactory
import com.bombombakery.app.data.model.SalesChannelDto
import com.bombombakery.app.data.repository.ProductRepository
import com.bombombakery.app.databinding.FragmentProductsBinding
import kotlinx.coroutines.launch

class ProductsFragment : Fragment() {

    private var _binding: FragmentProductsBinding? = null
    private val binding get() = _binding!!

    private val app by lazy { requireActivity().application as BombomApp }
    private val viewModel: ProductsViewModel by viewModels {
        simpleVmFactory { ProductsViewModel(ProductRepository(app.apiClient)) }
    }

    private var currentChannels: List<SalesChannelDto> = emptyList()

    private val productsAdapter = ProductsAdapter(
        onToggleProduct = { product, active ->
            viewModel.toggleProduct(product.id, active)
        },
        onAddVariant = { product ->
            ChannelPriceBottomSheet.showAddVariant(
                requireContext(),
                product,
                currentChannels,
            ) { name, sku, minStock, prices ->
                viewModel.createVariant(product.id, name, sku, minStock, prices)
            }
        },
        onToggleVariant = { variant, active ->
            viewModel.toggleVariant(variant.id, active)
        },
        onEditPrices = { product, variant ->
            ChannelPriceBottomSheet.showEditPrices(
                requireContext(),
                product,
                variant,
                currentChannels,
            ) { prices ->
                viewModel.updateChannelPrices(variant.id, prices)
            }
        },
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentProductsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvProducts.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProducts.adapter = productsAdapter

        binding.swipeRefresh.setOnRefreshListener { viewModel.load() }

        binding.etSearch.doAfterTextChanged { text ->
            viewModel.setSearch(text?.toString().orEmpty())
        }

        binding.fabAddProduct.setOnClickListener {
            ChannelPriceBottomSheet.showAddProduct(requireContext()) { name, category ->
                viewModel.createProduct(name, category)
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
                        currentChannels = state.data.channels
                        productsAdapter.submitList(state.data.products)
                        binding.tvEmpty.visibility =
                            if (state.data.products.isEmpty()) View.VISIBLE else View.GONE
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
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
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
        _binding = null
    }
}
