package com.assessment.login

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.*
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testButtonDisabledWhenFieldsEmpty() {
        val viewModel = LoginViewModel()
        composeTestRule.setContent {
            LoginScreen(viewModel) {}
        }
        composeTestRule.onNodeWithText("Login").assertIsNotEnabled()
    }

    @Test
    fun testOfflineShowsMessage() {
        val viewModel = LoginViewModel()
        viewModel.toggleOffline(true)
        composeTestRule.setContent {
            LoginScreen(viewModel) {}
        }
        composeTestRule.onNodeWithText("Offline Mode: Cannot login").assertExists()
    }
}
