package com.bombombakery.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.data.model.DashboardResponse
import com.bombombakery.app.data.repository.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: DashboardRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<DashboardResponse>>(UiState.Loading)
    val state: StateFlow<UiState<DashboardResponse>> = _state

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            repository.load()
                .onSuccess { _state.value = UiState.Success(it) }
                .onFailure { _state.value = UiState.Error(it.message ?: "Gagal memuat dashboard.") }
        }
    }
}
