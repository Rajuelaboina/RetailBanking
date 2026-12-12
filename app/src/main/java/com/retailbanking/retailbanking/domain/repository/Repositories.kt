package com.retailbanking.retailbanking.domain.repository

import com.retailbanking.retailbanking.domain.model.AccountSummary
import com.retailbanking.retailbanking.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun authenticate(username: String, password: String): Boolean
}

interface SessionRepository {
    val sessionFlow: Flow<UserSession>
    suspend fun saveSession(username: String)
    suspend fun clearSession()
}

interface BankingRepository {
    suspend fun getAccountSummary(): Result<AccountSummary>
}
