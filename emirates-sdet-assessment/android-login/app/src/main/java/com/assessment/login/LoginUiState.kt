package com.assessment.login

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isButtonEnabled: Boolean = false,
    val errorMessage: String? = null,
    val failureCount: Int = 0,
    val isLocked: Boolean = false,
    val isOffline: Boolean = false,
    val token: String? = null
)
