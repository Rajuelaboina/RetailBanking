package com.retailbanking.retailbanking.domain.model

data class Customer(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String,
    val website: String,
    val addressSummary: String,
    val companyName: String,
    val companyCatchPhrase: String,
)

enum class AccountType {
    CURRENT,
    SAVINGS,
    CREDIT_CARD,
}

data class MockTransaction(
    val id: String,
    val merchant: String,
    val category: String,
    val dateLabel: String,
    val amountGbp: Double,
    val formattedAmount: String,
    val isCredit: Boolean,
)

data class BankAccount(
    val id: String,
    val type: AccountType,
    val title: String,
    val maskedNumber: String,
    val sortCode: String,
    val balanceGbp: Double,
    val formattedBalance: String,
    val termsSummary: String,
    val recentTransactions: List<MockTransaction>,
)

data class AccountSummary(
    val customer: Customer,
    val accounts: List<BankAccount>,
    val totalBalanceGbp: Double,
    val formattedTotalBalance: String,
)

data class UserSession(
    val isLoggedIn: Boolean = false,
    val loginUsername: String = "",
)

enum class AuthValidationError {
    USERNAME_REQUIRED,
    PASSWORD_REQUIRED,
    PASSWORD_TOO_SHORT,
}

sealed interface AuthResult {
    data class Success(val username: String) : AuthResult
    data class ValidationError(
        val usernameError: AuthValidationError? = null,
        val passwordError: AuthValidationError? = null,
    ) : AuthResult

    data object InvalidCredentials : AuthResult
}
