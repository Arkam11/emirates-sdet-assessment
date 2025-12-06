package com.assessment.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val networkMonitor: NetworkMonitor = NetworkMonitor()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    fun onUsernameChanged(username: String) {
        _uiState.value = _uiState.value.copy(
            username = username,
            isButtonEnabled = username.isNotBlank() && _uiState.value.password.isNotBlank()
        )
    }

    fun onPasswordChanged(password: String) {
        _uiState.value = _uiState.value.copy(
            password = password,
            isButtonEnabled = password.isNotBlank() && _uiState.value.username.isNotBlank()
        )
    }

    fun login(onSuccess: (String) -> Unit) {
        val state = _uiState.value
        if (state.isLocked) return

        viewModelScope.launch {
            val offline = networkMonitor.isOffline
            val result = authRepository.login(state.username, state.password, offline)
            result.onSuccess { token ->
                _uiState.value = state.copy(token = token, errorMessage = null)
                onSuccess(token)
            }.onFailure {
                val failCount = state.failureCount + 1
                _uiState.value = state.copy(
                    failureCount = failCount,
                    isLocked = failCount >= 3,
                    errorMessage = it.message
                )
            }
        }
    }

    fun toggleOffline(isOffline: Boolean) {
        networkMonitor.isOffline = isOffline
        _uiState.value = _uiState.value.copy(isOffline = isOffline)
    }
}
