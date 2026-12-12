package com.retailbanking.retailbanking.domain.usecase

import com.retailbanking.retailbanking.domain.model.AccountSummary
import com.retailbanking.retailbanking.domain.model.AuthResult
import com.retailbanking.retailbanking.domain.model.AuthValidationError
import com.retailbanking.retailbanking.domain.repository.AuthRepository
import com.retailbanking.retailbanking.domain.repository.BankingRepository
import com.retailbanking.retailbanking.domain.repository.SessionRepository

class ValidateAndLoginUseCase(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(username: String, password: String): AuthResult {
        val trimmedUsername = username.trim()
        val usernameError = if (trimmedUsername.isEmpty()) {
            AuthValidationError.USERNAME_REQUIRED
        } else {
            null
        }
        val passwordError = when {
            password.isEmpty() -> AuthValidationError.PASSWORD_REQUIRED
            password.length < MIN_PASSWORD_LENGTH -> AuthValidationError.PASSWORD_TOO_SHORT
            else -> null
        }

        if (usernameError != null || passwordError != null) {
            return AuthResult.ValidationError(
                usernameError = usernameError,
                passwordError = passwordError,
            )
        }

        val isAuthenticated = authRepository.authenticate(trimmedUsername, password)
        return if (isAuthenticated) {
            // Never persist passwords — store only non-sensitive mock session flag and username.
            sessionRepository.saveSession(trimmedUsername)
            AuthResult.Success(trimmedUsername)
        } else {
            AuthResult.InvalidCredentials
        }
    }

    companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}

class GetAccountSummaryUseCase(
    private val bankingRepository: BankingRepository,
) {
    suspend operator fun invoke(): Result<AccountSummary> = bankingRepository.getAccountSummary()
}

class LogoutUseCase(
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke() {
        sessionRepository.clearSession()
    }
}
