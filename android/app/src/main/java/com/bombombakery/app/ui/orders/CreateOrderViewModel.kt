package com.bombombakery.app.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.data.model.CreateOrderRequest
import com.bombombakery.app.data.model.OrderDto
import com.bombombakery.app.data.model.OrderItemRequest
import com.bombombakery.app.data.model.ProductDto
import com.bombombakery.app.data.model.SalesChannelDto
import com.bombombakery.app.data.repository.OrderRepository
import com.bombombakery.app.data.repository.ProductRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CreateOrderCatalogData(
    val channels: List<SalesChannelDto>,
    val products: List<ProductDto>,
)

class CreateOrderViewModel(
    private val productRepo: ProductRepository,
    private val orderRepo: OrderRepository,
) : ViewModel() {

    private val _catalogState = MutableStateFlow<UiState<CreateOrderCatalogData>>(UiState.Loading)
    val catalogState: StateFlow<UiState<CreateOrderCatalogData>> = _catalogState

    private val _submitState = MutableStateFlow<UiState<OrderDto>?>(null)
    val submitState: StateFlow<UiState<OrderDto>?> = _submitState

    fun loadCatalog() {
        _catalogState.value = UiState.Loading
        viewModelScope.launch {
            val channelsDeferred = async { productRepo.getChannels() }
            val productsDeferred = async { productRepo.getProducts(activeOnly = true) }

            val channelsRes = channelsDeferred.await()
            val productsRes = productsDeferred.await()

            val channels = channelsRes.getOrElse {
                _catalogState.value = UiState.Error(Formatters.parseError(it))
                return@launch
            }
            val products = productsRes.getOrElse {
                _catalogState.value = UiState.Error(Formatters.parseError(it))
                return@launch
            }

            _catalogState.value = UiState.Success(CreateOrderCatalogData(channels, products))
        }
    }

    fun submitOrder(
        channelId: Long,
        customerName: String?,
        customerContact: String?,
        paymentMethod: String,
        notes: String?,
        confirmImmediately: Boolean,
        selectedItems: Map<Long, Int>,
    ) {
        if (selectedItems.isEmpty()) {
            _submitState.value = UiState.Error("Pilih minimal 1 item produk.")
            return
        }
        _submitState.value = UiState.Loading
        viewModelScope.launch {
            val request = CreateOrderRequest(
                channelId = channelId,
                customerName = customerName?.trim()?.ifEmpty { null },
                customerContact = customerContact?.trim()?.ifEmpty { null },
                paymentMethod = paymentMethod,
                notes = notes?.trim()?.ifEmpty { null },
                confirmImmediately = confirmImmediately,
                items = selectedItems.map { (variantId, qty) -> OrderItemRequest(variantId, qty) },
            )
            orderRepo.createOrder(request)
                .onSuccess { _submitState.value = UiState.Success(it) }
                .onFailure { _submitState.value = UiState.Error(Formatters.parseError(it)) }
        }
    }
}
