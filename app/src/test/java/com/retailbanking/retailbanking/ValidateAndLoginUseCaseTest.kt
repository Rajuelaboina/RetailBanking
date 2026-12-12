package com.retailbanking.retailbanking

import com.retailbanking.retailbanking.data.repository.MockAuthRepository
import com.retailbanking.retailbanking.domain.model.AuthResult
import com.retailbanking.retailbanking.domain.model.AuthValidationError
import com.retailbanking.retailbanking.domain.usecase.ValidateAndLoginUseCase
import com.retailbanking.retailbanking.fakes.FakeSessionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ValidateAndLoginUseCaseTest {

    private lateinit var sessionRepository: FakeSessionRepository
    private lateinit var useCase: ValidateAndLoginUseCase

    @Before
    fun setUp() {
        sessionRepository = FakeSessionRepository()
        useCase = ValidateAndLoginUseCase(
            authRepository = MockAuthRepository(simulatedDelayMs = 0L),
            sessionRepository = sessionRepository,
        )
    }

    @Test
    fun `valid credentials succeed and persist non-sensitive mock session`() = runTest {
        val result = useCase(
            username = MockAuthRepository.DEMO_USERNAME,
            password = MockAuthRepository.DEMO_PASSWORD,
        )

        assertEquals(AuthResult.Success("Rajuelaboina"), result)
        assertTrue(sessionRepository.currentSession.isLoggedIn)
        assertEquals("Rajuelaboina", sessionRepository.currentSession.loginUsername)
    }

    @Test
    fun `valid credentials with surrounding whitespace in username succeed`() = runTest {
        val result = useCase(
            username = "  Rajuelaboina  ",
            password = "Password123",
        )

        assertEquals(AuthResult.Success("Rajuelaboina"), result)
        assertTrue(sessionRepository.currentSession.isLoggedIn)
    }

    @Test
    fun `invalid credentials return InvalidCredentials and do not create session`() = runTest {
        val result = useCase(
            username = "wronguser",
            password = "WrongPassword",
        )

        assertEquals(AuthResult.InvalidCredentials, result)
        assertFalse(sessionRepository.currentSession.isLoggedIn)
    }

    @Test
    fun `blank username and blank password return both validation errors`() = runTest {
        val result = useCase(username = "   ", password = "")

        val error = result as AuthResult.ValidationError
        assertEquals(AuthValidationError.USERNAME_REQUIRED, error.usernameError)
        assertEquals(AuthValidationError.PASSWORD_REQUIRED, error.passwordError)
        assertFalse(sessionRepository.currentSession.isLoggedIn)
    }

    @Test
    fun `short password returns PASSWORD_TOO_SHORT validation error`() = runTest {
        val result = useCase(username = "testuser", password = "123")

        val error = result as AuthResult.ValidationError
        assertNull(error.usernameError)
        assertEquals(AuthValidationError.PASSWORD_TOO_SHORT, error.passwordError)
        assertFalse(sessionRepository.currentSession.isLoggedIn)
    }
}
