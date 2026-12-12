package com.retailbanking.retailbanking.data.repository

import com.retailbanking.retailbanking.data.local.MockAccountsDataSource
import com.retailbanking.retailbanking.data.remote.JsonPlaceholderApi
import com.retailbanking.retailbanking.data.remote.UserMapper
import com.retailbanking.retailbanking.domain.model.AccountSummary
import com.retailbanking.retailbanking.domain.repository.AuthRepository
import com.retailbanking.retailbanking.domain.repository.BankingRepository
import com.retailbanking.retailbanking.domain.repository.SessionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.IOException

class MockAuthRepository(
    private val simulatedDelayMs: Long = 350L,
) : AuthRepository {

    override suspend fun authenticate(username: String, password: String): Boolean {
        if (simulatedDelayMs > 0L) {
            delay(simulatedDelayMs)
        }
        val trimmed = username.trim()
        return (trimmed == DEMO_USERNAME || trimmed == LEGACY_DEMO_USERNAME) &&
            password == DEMO_PASSWORD
    }

    companion object {
        const val DEMO_USERNAME = "Rajuelaboina"
        const val LEGACY_DEMO_USERNAME = "testuser"
        const val DEMO_PASSWORD = "Password123"
    }
}

class BankingRepositoryImpl(
    private val api: JsonPlaceholderApi,
    private val mockAccountsDataSource: MockAccountsDataSource,
    private val sessionRepository: SessionRepository,
) : BankingRepository {

    override suspend fun getAccountSummary(): Result<AccountSummary> {
        return try {
            val users = api.getUsers()
            val primaryUser = users.firstOrNull()
                ?: return Result.failure(
                    IllegalStateException("No customer records were returned by the server."),
                )
            val activeLoginUsername = sessionRepository.sessionFlow
                .first()
                .loginUsername
                .ifBlank { MockAuthRepository.DEMO_USERNAME }

            val customer = UserMapper.toDomain(primaryUser).copy(
                name = CUSTOMER_NAME,
                username = activeLoginUsername,
                email = CUSTOMER_EMAIL,
                phone = CUSTOMER_PHONE,
                addressSummary = CUSTOMER_ADDRESS,
            )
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

    companion object {
        const val CUSTOMER_NAME = "Raju Elaboina"
        const val CUSTOMER_EMAIL = "raju.elaboina@gmail.com"
        const val CUSTOMER_PHONE = "9959279591"
        const val CUSTOMER_ADDRESS = "8-2-3-228/1280/160, Jawaharnagar, Yousufguda, Hyderabad 500045"
    }
}
