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

    private val _resetFeedback = MutableStateFlow<Result<String>?>(null)
    val resetFeedback: StateFlow<Result<String>?> = _resetFeedback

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

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _resetFeedback.value = Result.failure(IllegalArgumentException("Masukkan email akun terlebih dahulu."))
            return
        }
        viewModelScope.launch {
            authRepository.sendPasswordReset(email)
                .onSuccess {
                    _resetFeedback.value = Result.success("Link reset kata sandi dikirim ke ${email.trim()}.")
                }
                .onFailure {
                    _resetFeedback.value = Result.failure(it)
                }
        }
    }

    fun clearResetFeedback() {
        _resetFeedback.value = null
    }
}
