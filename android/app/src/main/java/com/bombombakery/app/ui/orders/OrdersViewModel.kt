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

class OrdersViewModel(private val repo: OrderRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<OrderDto>>>(UiState.Loading)
    val state: StateFlow<UiState<List<OrderDto>>> = _state

    var currentStatus: String? = null
        private set
    var currentSearch: String = ""
        private set

    fun setStatus(status: String?) {
        currentStatus = status
        load()
    }

    fun setSearch(query: String) {
        currentSearch = query
        load()
    }

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            repo.getOrders(status = currentStatus, search = currentSearch)
                .onSuccess { _state.value = UiState.Success(it) }
                .onFailure { _state.value = UiState.Error(Formatters.parseError(it)) }
        }
    }
}
