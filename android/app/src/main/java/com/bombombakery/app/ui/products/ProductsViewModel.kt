package com.bombombakery.app.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.data.model.ChannelPriceInput
import com.bombombakery.app.data.model.ProductDto
import com.bombombakery.app.data.model.SalesChannelDto
import com.bombombakery.app.data.repository.ProductRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

data class ProductsCatalogState(
    val channels: List<SalesChannelDto>,
    val products: List<ProductDto>,
)

class ProductsViewModel(private val repo: ProductRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<ProductsCatalogState>>(UiState.Loading)
    val state: StateFlow<UiState<ProductsCatalogState>> = _state

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback

    private var cachedChannels: List<SalesChannelDto> = emptyList()
    private var cachedProducts: List<ProductDto> = emptyList()
    var searchQuery: String = ""
        private set

    fun setSearch(query: String) {
        searchQuery = query.trim()
        emitFiltered()
    }

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            val channelsDef = async { repo.getChannels() }
            val productsDef = async { repo.getProducts(activeOnly = false) }

            val channels = channelsDef.await().getOrElse {
                _state.value = UiState.Error(Formatters.parseError(it))
                return@launch
            }
            val products = productsDef.await().getOrElse {
                _state.value = UiState.Error(Formatters.parseError(it))
                return@launch
            }

            cachedChannels = channels
            cachedProducts = products
            emitFiltered()
        }
    }

    private fun emitFiltered() {
        val filtered = if (searchQuery.isEmpty()) {
            cachedProducts
        } else {
            val q = searchQuery.lowercase()
            cachedProducts.filter { p ->
                p.name.lowercase().contains(q) ||
                    p.category.lowercase().contains(q) ||
                    p.variants.any { it.name.lowercase().contains(q) }
            }
        }
        _state.value = UiState.Success(ProductsCatalogState(cachedChannels, filtered))
    }

    fun createProduct(name: String, category: String) {
        viewModelScope.launch {
            repo.createProduct(name, category)
                .onSuccess {
                    _feedback.value = "Produk ${it.name} ditambahkan."
                    load()
                }
                .onFailure { _feedback.value = Formatters.parseError(it) }
        }
    }

    fun toggleProduct(productId: Long, isActive: Boolean) {
        viewModelScope.launch {
            repo.toggleProduct(productId, isActive)
                .onSuccess {
                    _feedback.value = if (isActive) "Produk diaktifkan." else "Produk dinonaktifkan."
                    load()
                }
                .onFailure {
                    _feedback.value = Formatters.parseError(it)
                    load()
                }
        }
    }

    fun createVariant(
        productId: Long,
        name: String,
        sku: String?,
        minStock: Int,
        prices: List<ChannelPriceInput>,
    ) {
        viewModelScope.launch {
            repo.createVariant(productId, name, sku, minStock, prices)
                .onSuccess {
                    _feedback.value = "Varian ${it.name} ditambahkan."
                    load()
                }
                .onFailure { _feedback.value = Formatters.parseError(it) }
        }
    }

    fun toggleVariant(variantId: Long, isActive: Boolean) {
        viewModelScope.launch {
            repo.toggleVariant(variantId, isActive)
                .onSuccess {
                    _feedback.value = if (isActive) "Varian diaktifkan." else "Varian dinonaktifkan."
                    load()
                }
                .onFailure {
                    _feedback.value = Formatters.parseError(it)
                    load()
                }
        }
    }

    fun updateChannelPrices(variantId: Long, prices: List<ChannelPriceInput>) {
        viewModelScope.launch {
            repo.updateChannelPrices(variantId, prices)
                .onSuccess {
                    _feedback.value = "Harga multi-kanal diperbarui."
                    load()
                }
                .onFailure { _feedback.value = Formatters.parseError(it) }
        }
    }

    fun uploadProductImage(productId: Long, image: MultipartBody.Part) {
        viewModelScope.launch {
            repo.uploadProductImage(productId, image)
                .onSuccess {
                    _feedback.value = "Foto produk ${it.name} diperbarui."
                    load()
                }
                .onFailure { _feedback.value = Formatters.parseError(it) }
        }
    }

    fun uploadVariantImage(variantId: Long, image: MultipartBody.Part) {
        viewModelScope.launch {
            repo.uploadVariantImage(variantId, image)
                .onSuccess {
                    _feedback.value = "Foto varian ${it.name} diperbarui."
                    load()
                }
                .onFailure { _feedback.value = Formatters.parseError(it) }
        }
    }

    fun deleteProduct(productId: Long) {
        viewModelScope.launch {
            repo.deleteProduct(productId)
                .onSuccess { msg ->
                    _feedback.value = msg
                    load()
                }
                .onFailure { _feedback.value = Formatters.parseError(it) }
        }
    }

    fun deleteVariant(variantId: Long) {
        viewModelScope.launch {
            repo.deleteVariant(variantId)
                .onSuccess { msg ->
                    _feedback.value = msg
                    load()
                }
                .onFailure { _feedback.value = Formatters.parseError(it) }
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }
}
