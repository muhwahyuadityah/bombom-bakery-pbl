package com.bombombakery.app.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.data.model.OrderDto
import com.bombombakery.app.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrderDetailViewModel(private val repo: OrderRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<OrderDto>>(UiState.Loading)
    val state: StateFlow<UiState<OrderDto>> = _state

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage

    fun load(orderId: Long) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            repo.getOrder(orderId)
                .onSuccess { _state.value = UiState.Success(it) }
                .onFailure { _state.value = UiState.Error(Formatters.parseError(it)) }
        }
    }

    fun confirm(orderId: Long) = performAction("Pesanan dikonfirmasi & stok dialokasikan.") {
        repo.confirmOrder(orderId)
    }

    fun complete(orderId: Long) = performAction("Pesanan selesai & stok fisik terpotong.") {
        repo.completeOrder(orderId)
    }

    fun cancel(orderId: Long) = performAction("Pesanan dibatalkan.") {
        repo.cancelOrder(orderId)
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    private fun performAction(successText: String, call: suspend () -> Result<OrderDto>) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            call()
                .onSuccess {
                    _state.value = UiState.Success(it)
                    _actionMessage.value = successText
                }
                .onFailure {
                    _state.value = UiState.Error(Formatters.parseError(it))
                }
        }
    }
}
