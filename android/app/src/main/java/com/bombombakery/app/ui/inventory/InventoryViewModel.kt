package com.bombombakery.app.ui.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.data.model.ProductVariantDto
import com.bombombakery.app.data.model.StockHistoryDto
import com.bombombakery.app.data.repository.InventoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class InventoryViewModel(private val repo: InventoryRepository) : ViewModel() {

    enum class Mode { STOCK, HISTORY }

    private val _mode = MutableStateFlow(Mode.STOCK)
    val mode: StateFlow<Mode> = _mode

    private val _stockState = MutableStateFlow<UiState<List<ProductVariantDto>>>(UiState.Loading)
    val stockState: StateFlow<UiState<List<ProductVariantDto>>> = _stockState

    private val _historyState = MutableStateFlow<UiState<List<StockHistoryDto>>>(UiState.Loading)
    val historyState: StateFlow<UiState<List<StockHistoryDto>>> = _historyState

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback

    var searchQuery: String = ""
        private set

    fun setMode(mode: Mode) {
        _mode.value = mode
        load()
    }

    fun setSearch(query: String) {
        searchQuery = query
        if (_mode.value == Mode.STOCK) loadStock()
    }

    fun load() {
        when (_mode.value) {
            Mode.STOCK -> loadStock()
            Mode.HISTORY -> loadHistories()
        }
    }

    private fun loadStock() {
        _stockState.value = UiState.Loading
        viewModelScope.launch {
            repo.getInventory(searchQuery)
                .onSuccess { _stockState.value = UiState.Success(it) }
                .onFailure { _stockState.value = UiState.Error(Formatters.parseError(it)) }
        }
    }

    private fun loadHistories() {
        _historyState.value = UiState.Loading
        viewModelScope.launch {
            repo.getHistories()
                .onSuccess { _historyState.value = UiState.Success(it) }
                .onFailure { _historyState.value = UiState.Error(Formatters.parseError(it)) }
        }
    }

    fun recordProduction(variantId: Long, quantity: Int, note: String?) {
        viewModelScope.launch {
            repo.recordProduction(variantId, quantity, note)
                .onSuccess {
                    _feedback.value = "Produksi +$quantity ditambahkan ke stok fisik."
                    loadStock()
                }
                .onFailure { _feedback.value = Formatters.parseError(it) }
        }
    }

    fun adjustStock(variantId: Long, physicalStock: Int, note: String) {
        viewModelScope.launch {
            repo.adjustStock(variantId, physicalStock, note)
                .onSuccess {
                    _feedback.value = "Penyesuaian stok berhasil disimpan."
                    loadStock()
                }
                .onFailure { _feedback.value = Formatters.parseError(it) }
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }
}
