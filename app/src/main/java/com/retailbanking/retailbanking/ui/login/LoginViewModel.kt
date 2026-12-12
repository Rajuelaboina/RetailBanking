package com.retailbanking.retailbanking.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.retailbanking.retailbanking.data.repository.MockAuthRepository
import com.retailbanking.retailbanking.domain.model.AuthResult
import com.retailbanking.retailbanking.domain.model.AuthValidationError
import com.retailbanking.retailbanking.domain.usecase.ValidateAndLoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val usernameError: AuthValidationError? = null,
    val passwordError: AuthValidationError? = null,
    val hasInvalidCredentialsError: Boolean = false,
    val isLoading: Boolean = false,
    val isLoginSuccess: Boolean = false,
)

class LoginViewModel(
    private val validateAndLoginUseCase: ValidateAndLoginUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update {
            it.copy(
                username = value,
                usernameError = null,
                hasInvalidCredentialsError = false,
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                hasInvalidCredentialsError = false,
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onFillDemoCredentials() {
        _uiState.update {
            it.copy(
                username = MockAuthRepository.DEMO_USERNAME,
                password = MockAuthRepository.DEMO_PASSWORD,
                usernameError = null,
                passwordError = null,
                hasInvalidCredentialsError = false,
            )
        }
    }

    fun onLoginClick() {
        val current = _uiState.value
        if (current.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    usernameError = null,
                    passwordError = null,
                    hasInvalidCredentialsError = false,
                )
            }

            when (val result = validateAndLoginUseCase(current.username, current.password)) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccess = true,
                            password = "",
                        )
                    }
                }

                is AuthResult.ValidationError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            usernameError = result.usernameError,
                            passwordError = result.passwordError,
                        )
                    }
                }

                AuthResult.InvalidCredentials -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            hasInvalidCredentialsError = true,
                        )
                    }
                }
            }
        }
    }

    fun onLoginSuccessConsumed() {
        _uiState.update { it.copy(isLoginSuccess = false) }
    }

    companion object {
        fun factory(validateAndLoginUseCase: ValidateAndLoginUseCase): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LoginViewModel(validateAndLoginUseCase) as T
                }
            }
    }
}
