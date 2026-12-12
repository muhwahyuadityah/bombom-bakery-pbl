package com.bombombakery.app.ui.products

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bombombakery.app.BombomApp
import com.bombombakery.app.core.ui.MotionSupport
import com.bombombakery.app.core.ui.ProductImageHelper
import com.bombombakery.app.core.ui.showCapsule
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.core.util.simpleVmFactory
import com.bombombakery.app.data.model.SalesChannelDto
import com.bombombakery.app.data.repository.ProductRepository
import com.bombombakery.app.databinding.FragmentProductsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class ProductsFragment : Fragment() {

    private var _binding: FragmentProductsBinding? = null
    private val binding get() = _binding!!

    private val app by lazy { requireActivity().application as BombomApp }
    private val viewModel: ProductsViewModel by viewModels {
        simpleVmFactory { ProductsViewModel(ProductRepository(app.apiClient)) }
    }

    private var currentChannels: List<SalesChannelDto> = emptyList()
    private var pendingPhotoProductId: Long? = null
    private var pendingPhotoVariantId: Long? = null

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val productId = pendingPhotoProductId
        val variantId = pendingPhotoVariantId
        pendingPhotoProductId = null
        pendingPhotoVariantId = null
        if (uri == null || (productId == null && variantId == null)) return@registerForActivityResult

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching { ProductImageHelper.toCompressedMultipart(requireContext(), uri) }
                .onSuccess { part ->
                    if (variantId != null) {
                        viewModel.uploadVariantImage(variantId, part)
                    } else if (productId != null) {
                        viewModel.uploadProductImage(productId, part)
                    }
                }
                .onFailure { showCapsule(it.message ?: "Gagal memproses foto.", isError = true) }
        }
    }

    private val productsAdapter by lazy {
        ProductsAdapter(
            apiBaseUrl = app.tokenManager.getBaseUrl(),
            onPickPhoto = { product ->
                pendingPhotoVariantId = null
                pendingPhotoProductId = product.id
                pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onPickVariantPhoto = { variant ->
                pendingPhotoProductId = null
                pendingPhotoVariantId = variant.id
                pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onToggleProduct = { product, active ->
                viewModel.toggleProduct(product.id, active)
            },
            onDeleteProduct = { product ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Hapus Produk?")
                    .setMessage("${product.name} beserta seluruh variannya akan dihapus dari katalog dan Dashboard (riwayat pesanan tetap aman).")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Hapus") { _, _ -> viewModel.deleteProduct(product.id) }
                    .show()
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
            onDeleteVariant = { variant ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Hapus Varian?")
                    .setMessage("Varian ${variant.name} akan dihapus dari katalog dan Dashboard (riwayat pesanan tetap aman).")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Hapus") { _, _ -> viewModel.deleteVariant(variant.id) }
                    .show()
            },
        )
    }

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

        MotionSupport.attachTactilePress(binding.fabAddProduct)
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
        _binding = null
    }
}
