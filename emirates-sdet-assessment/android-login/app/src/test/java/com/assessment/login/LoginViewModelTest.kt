package com.assessment.login

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        viewModel = LoginViewModel()
    }

    @Test
    fun testLoginSuccess() = runTest {
        viewModel.onUsernameChanged("user")
        viewModel.onPasswordChanged("pass")

        var tokenResult: String? = null
        viewModel.login { tokenResult = it }

        kotlinx.coroutines.delay(250)
        assertEquals("TOKEN12345", tokenResult)
    }

    @Test
    fun testLoginFailureAndLockout() = runTest {
        viewModel.onUsernameChanged("wrong")
        viewModel.onPasswordChanged("wrong")
        repeat(3) { viewModel.login {}; kotlinx.coroutines.delay(250) }
        assertTrue(viewModel.uiState.value.isLocked)
    }
}
