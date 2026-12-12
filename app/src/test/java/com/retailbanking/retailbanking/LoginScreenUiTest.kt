package com.retailbanking.retailbanking

import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.retailbanking.retailbanking.data.repository.MockAuthRepository
import com.retailbanking.retailbanking.domain.usecase.ValidateAndLoginUseCase
import com.retailbanking.retailbanking.fakes.FakeSessionRepository
import com.retailbanking.retailbanking.ui.login.LoginScreen
import com.retailbanking.retailbanking.ui.login.LoginViewModel
import com.retailbanking.retailbanking.ui.theme.SterlingBankTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LoginScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun emptyLoginShowsValidationErrors_invalidShowsBanner_validTriggersSuccess() {
        val sessionRepo = FakeSessionRepository()
        val viewModel = LoginViewModel(
            validateAndLoginUseCase = ValidateAndLoginUseCase(
                authRepository = MockAuthRepository(simulatedDelayMs = 0L),
                sessionRepository = sessionRepo,
            ),
        )
        var loginSucceeded = false

        composeTestRule.setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            SterlingBankTheme {
                LoginScreen(
                    uiState = state,
                    onUsernameChange = viewModel::onUsernameChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
                    onLoginClick = viewModel::onLoginClick,
                    onLoginSuccess = {
                        loginSucceeded = true
                        viewModel.onLoginSuccessConsumed()
                    },
                )
            }
        }

        composeTestRule.onNodeWithTag("login_submit_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("login_username_error").assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_password_error").assertIsDisplayed()

        composeTestRule.onNodeWithTag("login_username_input").performTextInput("wronguser")
        composeTestRule.onNodeWithTag("login_password_input").performTextInput("WrongPass123")
        composeTestRule.onNodeWithTag("login_submit_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("login_error_banner").assertIsDisplayed()

        composeTestRule.onNodeWithTag("login_username_input")
            .performTextReplacement(MockAuthRepository.DEMO_USERNAME)
        composeTestRule.onNodeWithTag("login_password_input")
            .performTextReplacement(MockAuthRepository.DEMO_PASSWORD)
        composeTestRule.onNodeWithTag("login_submit_button").performClick()
        composeTestRule.waitForIdle()

        assertTrue(loginSucceeded)
        assertTrue(sessionRepo.currentSession.isLoggedIn)
    }
}
