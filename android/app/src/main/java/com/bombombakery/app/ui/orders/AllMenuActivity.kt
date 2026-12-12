package com.bombombakery.app.ui.orders

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.bombombakery.app.BombomApp
import com.bombombakery.app.R
import com.bombombakery.app.core.ui.MotionSupport
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.core.util.applySystemBarInsets
import com.bombombakery.app.core.util.enableWarmEdgeToEdge
import com.bombombakery.app.data.model.ProductSummaryDto
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.data.repository.ProductRepository
import com.bombombakery.app.databinding.ActivityAllMenuBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class AllMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAllMenuBinding
    private val app by lazy { application as BombomApp }
    private val repo by lazy { ProductRepository(app.apiClient) }

    private var allVariants: List<ProductVariantDto> = emptyList()
    private var selectedFilterTag: String = FILTER_ALL
    private var searchQuery: String = ""

    private val adapter by lazy {
        AllMenuGridAdapter(app.tokenManager.getBaseUrl()) { variant ->
            startActivity(
                Intent(this, CreateOrderActivity::class.java)
                    .putExtra(CreateOrderActivity.EXTRA_VARIANT_ID, variant.id),
            )
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableWarmEdgeToEdge()
        binding = ActivityAllMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        MotionSupport.attachTactilePress(binding.btnBack)
        binding.btnBack.setOnClickListener { finish() }

        binding.rvAllMenu.layoutManager = GridLayoutManager(this, 2)
        binding.rvAllMenu.adapter = adapter

        binding.etSearch.doAfterTextChanged { text ->
            searchQuery = text?.toString().orEmpty().trim()
            applyFilter()
        }

        binding.swipeRefresh.setOnRefreshListener { loadMenu() }
    }

    override fun onResume() {
        super.onResume()
        loadMenu()
    }

    private fun loadMenu() {
        binding.swipeRefresh.isRefreshing = true
        binding.tvErrorBanner.visibility = View.GONE
        lifecycleScope.launch {
            repo.getProducts(activeOnly = true)
                .onSuccess { products ->
                    binding.swipeRefresh.isRefreshing = false
                    allVariants = products
                        .filter { it.isActive }
                        .flatMap { product ->
                            product.variants
                                .filter { it.isActive }
                                .map { variant ->
                                    variant.copy(
                                        imageUrl = variant.imageUrl ?: product.imageUrl,
                                        product = variant.product ?: ProductSummaryDto(
                                            id = product.id,
                                            name = product.name,
                                            category = product.category,
                                            imageUrl = product.imageUrl,
                                            isActive = product.isActive,
                                        ),
                                    )
                                }
                        }
                    renderFilterChips()
                    applyFilter()
                }
                .onFailure {
                    binding.swipeRefresh.isRefreshing = false
                    binding.tvErrorBanner.visibility = View.VISIBLE
                    binding.tvErrorBanner.text = Formatters.parseError(it)
                }
        }
    }

    private fun renderFilterChips() {
        val categories = allVariants
            .mapNotNull { it.product?.category?.takeIf(String::isNotBlank) }
            .distinct()

        val options = buildList {
            add(FILTER_ALL to "Semua")
            add(FILTER_BEST to "Terlaris")
            add(FILTER_AVAILABLE to "Tersedia")
            categories.forEach { cat -> add("$CATEGORY_PREFIX$cat" to cat) }
        }

        if (options.none { it.first == selectedFilterTag }) {
            selectedFilterTag = FILTER_ALL
        }

        binding.chipGroupFilters.setOnCheckedStateChangeListener(null)
        binding.chipGroupFilters.removeAllViews()
        val chipContext = ContextThemeWrapper(this, R.style.Widget_Bombom_Chip)
        options.forEach { (tagValue, label) ->
            val chip = Chip(chipContext).apply {
                id = View.generateViewId()
                text = label
                isCheckable = true
                tag = tagValue
                isChecked = tagValue == selectedFilterTag
            }
            binding.chipGroupFilters.addView(chip)
        }

        binding.chipGroupFilters.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<Chip>(checkedId) ?: return@setOnCheckedStateChangeListener
            selectedFilterTag = (chip.tag as? String) ?: FILTER_ALL
            applyFilter()
        }
    }

    private fun applyFilter() {
        val q = searchQuery.lowercase()
        var list = allVariants.filter { variant ->
            val matchQuery = q.isEmpty() ||
                variant.name.lowercase().contains(q) ||
                (variant.product?.name?.lowercase()?.contains(q) == true) ||
                (variant.product?.category?.lowercase()?.contains(q) == true)

            val matchTag = when {
                selectedFilterTag == FILTER_AVAILABLE -> variant.availableStock > 0
                selectedFilterTag.startsWith(CATEGORY_PREFIX) ->
                    variant.product?.category == selectedFilterTag.removePrefix(CATEGORY_PREFIX)
                else -> true
            }
            matchQuery && matchTag
        }

        list = if (selectedFilterTag == FILTER_BEST) {
            list.sortedWith(
                compareByDescending<ProductVariantDto> { it.soldCount }
                    .thenByDescending { it.availableStock > 0 },
            )
        } else {
            list.sortedByDescending { it.availableStock > 0 }
        }

        adapter.submitList(list)
        binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    companion object {
        private const val FILTER_ALL = "all"
        private const val FILTER_BEST = "best"
        private const val FILTER_AVAILABLE = "available"
        private const val CATEGORY_PREFIX = "cat:"
    }
}
