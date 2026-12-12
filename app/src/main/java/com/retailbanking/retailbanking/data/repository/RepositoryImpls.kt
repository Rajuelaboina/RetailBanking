package com.retailbanking.retailbanking.data.repository

import com.retailbanking.retailbanking.data.local.MockAccountsDataSource
import com.retailbanking.retailbanking.data.remote.JsonPlaceholderApi
import com.retailbanking.retailbanking.data.remote.UserMapper
import com.retailbanking.retailbanking.domain.model.AccountSummary
import com.retailbanking.retailbanking.domain.repository.AuthRepository
import com.retailbanking.retailbanking.domain.repository.BankingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import retrofit2.HttpException
import java.io.IOException

class MockAuthRepository(
    private val simulatedDelayMs: Long = 350L,
) : AuthRepository {

    override suspend fun authenticate(username: String, password: String): Boolean {
        if (simulatedDelayMs > 0L) {
            delay(simulatedDelayMs)
        }
        return username.trim() == DEMO_USERNAME && password == DEMO_PASSWORD
    }

    companion object {
        const val DEMO_USERNAME = "testuser"
        const val DEMO_PASSWORD = "Password123"
    }
}

class BankingRepositoryImpl(
    private val api: JsonPlaceholderApi,
    private val mockAccountsDataSource: MockAccountsDataSource,
) : BankingRepository {

    override suspend fun getAccountSummary(): Result<AccountSummary> {
        return try {
            val users = api.getUsers()
            val primaryUser = users.firstOrNull()
                ?: return Result.failure(
                    IllegalStateException("No customer records were returned by the server."),
                )
            val customer = UserMapper.toDomain(primaryUser)
            val accounts = mockAccountsDataSource.getMockAccounts()
            val totalBalance = accounts.sumOf { it.balanceGbp }

            Result.success(
                AccountSummary(
                    customer = customer,
                    accounts = accounts,
                    totalBalanceGbp = totalBalance,
                    formattedTotalBalance = MockAccountsDataSource.formatGbp(totalBalance),
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(
                IOException("Network unavailable. Please check your internet connection and try again.", e),
            )
        } catch (e: HttpException) {
            Result.failure(
                IllegalStateException("Server error (${e.code()}). Please try again shortly.", e),
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(e.message ?: "Unable to load your customer profile.", e),
            )
        }
    }
}
