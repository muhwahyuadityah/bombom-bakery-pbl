package com.bombombakery.app.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.data.model.UserDto
import com.bombombakery.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<UserDto>?>(null)
    val state: StateFlow<UiState<UserDto>?> = _state

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = UiState.Error("Email dan kata sandi wajib diisi.")
            return
        }
        _state.value = UiState.Loading
        viewModelScope.launch {
            authRepository.login(email, password)
                .onSuccess { _state.value = UiState.Success(it) }
                .onFailure { _state.value = UiState.Error(it.message ?: "Login gagal.") }
        }
    }
}
