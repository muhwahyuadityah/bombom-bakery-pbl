package com.bombombakery.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.data.model.AuditLogDto
import com.bombombakery.app.data.model.UserDto
import com.bombombakery.app.data.repository.AuthRepository
import com.bombombakery.app.data.repository.ReportRepository
import com.bombombakery.app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AccountViewModel(
    private val authRepo: AuthRepository,
    private val userRepo: UserRepository,
    private val reportRepo: ReportRepository,
    private val isSuperadmin: Boolean,
) : ViewModel() {

    private val _usersState = MutableStateFlow<UiState<List<UserDto>>>(UiState.Success(emptyList()))
    val usersState: StateFlow<UiState<List<UserDto>>> = _usersState

    private val _auditLogsState = MutableStateFlow<UiState<List<AuditLogDto>>>(UiState.Success(emptyList()))
    val auditLogsState: StateFlow<UiState<List<AuditLogDto>>> = _auditLogsState

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback

    private val _loggedOut = MutableStateFlow(false)
    val loggedOut: StateFlow<Boolean> = _loggedOut

    fun loadUsers() {
        if (!isSuperadmin) return
        _usersState.value = UiState.Loading
        viewModelScope.launch {
            userRepo.getUsers()
                .onSuccess { _usersState.value = UiState.Success(it) }
                .onFailure { _usersState.value = UiState.Error(Formatters.parseError(it)) }
        }
    }

    fun loadAuditLogs() {
        if (!isSuperadmin) return
        _auditLogsState.value = UiState.Loading
        viewModelScope.launch {
            reportRepo.getAuditLogs()
                .onSuccess { _auditLogsState.value = UiState.Success(it) }
                .onFailure { _auditLogsState.value = UiState.Error(Formatters.parseError(it)) }
        }
    }

    fun createAdmin(name: String, email: String, password: String) {
        viewModelScope.launch {
            userRepo.createAdmin(name, email, password)
                .onSuccess {
                    _feedback.value = "Akun Admin ${it.name} berhasil dibuat."
                    loadUsers()
                }
                .onFailure { _feedback.value = Formatters.parseError(it) }
        }
    }

    fun toggleActive(userId: Long, isActive: Boolean) {
        viewModelScope.launch {
            userRepo.setUserActive(userId, isActive)
                .onSuccess {
                    _feedback.value = if (isActive) "Akun diaktifkan." else "Akun dinonaktifkan."
                    loadUsers()
                }
                .onFailure {
                    _feedback.value = Formatters.parseError(it)
                    loadUsers()
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepo.logout()
            _loggedOut.value = true
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }
}
