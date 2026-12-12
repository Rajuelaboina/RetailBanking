package com.retailbanking.retailbanking

import com.retailbanking.retailbanking.data.repository.MockAuthRepository
import com.retailbanking.retailbanking.domain.model.AuthValidationError
import com.retailbanking.retailbanking.domain.usecase.ValidateAndLoginUseCase
import com.retailbanking.retailbanking.fakes.FakeSessionRepository
import com.retailbanking.retailbanking.fakes.MainDispatcherRule
import com.retailbanking.retailbanking.ui.login.LoginViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(sessionRepo: FakeSessionRepository = FakeSessionRepository()): LoginViewModel {
        return LoginViewModel(
            validateAndLoginUseCase = ValidateAndLoginUseCase(
                authRepository = MockAuthRepository(simulatedDelayMs = 0L),
                sessionRepository = sessionRepo,
            ),
        )
    }

    @Test
    fun `submitting empty fields sets username and password validation errors`() = runTest {
        val viewModel = createViewModel()

        viewModel.onLoginClick()

        val state = viewModel.uiState.value
        assertEquals(AuthValidationError.USERNAME_REQUIRED, state.usernameError)
        assertEquals(AuthValidationError.PASSWORD_REQUIRED, state.passwordError)
        assertFalse(state.isLoginSuccess)
    }

    @Test
    fun `invalid credentials set invalid credentials flag and typing clears it`() = runTest {
        val viewModel = createViewModel()

        viewModel.onUsernameChange("wronguser")
        viewModel.onPasswordChange("WrongPassword1")
        viewModel.onLoginClick()

        assertTrue(viewModel.uiState.value.hasInvalidCredentialsError)
        assertFalse(viewModel.uiState.value.isLoginSuccess)

        viewModel.onUsernameChange("testuser")
        assertFalse(viewModel.uiState.value.hasInvalidCredentialsError)
    }

    @Test
    fun `filling demo credentials and logging in succeeds and clears password from state`() = runTest {
        val sessionRepo = FakeSessionRepository()
        val viewModel = createViewModel(sessionRepo)

        viewModel.onFillDemoCredentials()
        viewModel.onLoginClick()

        val state = viewModel.uiState.value
        assertTrue(state.isLoginSuccess)
        assertEquals("", state.password)
        assertNull(state.usernameError)
        assertNull(state.passwordError)
        assertFalse(state.hasInvalidCredentialsError)
        assertTrue(sessionRepo.currentSession.isLoggedIn)
    }
}
