package com.assessment.login

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = viewModel(),
    onNavigate: () -> Unit
) {
    val state = viewModel.uiState.collectAsState().value

    Column(modifier = Modifier.padding(16.dp)) {
        if (state.isOffline) {
            Text("Offline Mode: Cannot login", color = MaterialTheme.colors.error)
        }

        TextField(
            value = state.username,
            onValueChange = { viewModel.onUsernameChanged(it) },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = state.password,
            onValueChange = { viewModel.onPasswordChanged(it) },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { viewModel.login { onNavigate() } },
            enabled = state.isButtonEnabled && !state.isLocked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isLocked) "Locked" else "Login")
        }

        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colors.error)
        }

        if (state.failureCount > 0) {
            Text("Failures: ${state.failureCount}")
        }

        state.token?.let {
            Text("Token: $it")
        }
    }
}
