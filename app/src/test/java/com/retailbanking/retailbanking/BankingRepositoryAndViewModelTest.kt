package com.retailbanking.retailbanking

import com.retailbanking.retailbanking.data.local.MockAccountsDataSource
import com.retailbanking.retailbanking.data.repository.BankingRepositoryImpl
import com.retailbanking.retailbanking.domain.model.UserSession
import com.retailbanking.retailbanking.domain.usecase.GetAccountSummaryUseCase
import com.retailbanking.retailbanking.domain.usecase.LogoutUseCase
import com.retailbanking.retailbanking.fakes.FakeJsonPlaceholderApi
import com.retailbanking.retailbanking.fakes.FakeSessionRepository
import com.retailbanking.retailbanking.fakes.MainDispatcherRule
import com.retailbanking.retailbanking.ui.home.BankingViewModel
import com.retailbanking.retailbanking.ui.home.CustomerDataState
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class BankingRepositoryAndViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `getAccountSummary returns first API customer and three mocked GBP accounts`() = runTest {
        val fakeApi = FakeJsonPlaceholderApi()
        val repository = BankingRepositoryImpl(
            api = fakeApi,
            mockAccountsDataSource = MockAccountsDataSource(),
        )

        val result = repository.getAccountSummary()

        assertTrue(result.isSuccess)
        val summary = result.getOrThrow()
        assertEquals("Leanne Graham", summary.customer.name)
        assertEquals("Bret", summary.customer.username)
        assertEquals("Sincere@april.biz", summary.customer.email)
        assertEquals(3, summary.accounts.size)
        assertEquals("Current Account", summary.accounts[0].title)
        assertEquals("**** 1234", summary.accounts[0].maskedNumber)
        assertEquals("£5,250.00", summary.accounts[0].formattedBalance)
        assertEquals("Savings Account", summary.accounts[1].title)
        assertEquals("**** 5678", summary.accounts[1].maskedNumber)
        assertEquals("£12,750.00", summary.accounts[1].formattedBalance)
        assertEquals("Credit Card", summary.accounts[2].title)
        assertEquals("**** 9012", summary.accounts[2].maskedNumber)
        assertEquals("£1,200.00", summary.accounts[2].formattedBalance)
        assertEquals("£19,200.00", summary.formattedTotalBalance)
    }

    @Test
    fun `API network failure produces meaningful Error state and retry recovers`() = runTest {
        val fakeApi = FakeJsonPlaceholderApi(
            exceptionToThrow = IOException("No internet"),
        )
        val sessionRepo = FakeSessionRepository(UserSession(isLoggedIn = true, loginUsername = "testuser"))
        val repository = BankingRepositoryImpl(fakeApi, MockAccountsDataSource())
        val viewModel = BankingViewModel(
            getAccountSummaryUseCase = GetAccountSummaryUseCase(repository),
            logoutUseCase = LogoutUseCase(sessionRepo),
            sessionRepository = sessionRepo,
        )

        viewModel.loadAccountSummaryIfNeeded()
        val errorState = viewModel.uiState.value.dataState
        assertTrue(errorState is CustomerDataState.Error)
        assertTrue((errorState as CustomerDataState.Error).message.contains("Network unavailable"))

        fakeApi.exceptionToThrow = null
        viewModel.retryLoad()

        val recovered = viewModel.uiState.value.dataState
        assertTrue(recovered is CustomerDataState.Success)
        assertEquals("Leanne Graham", (recovered as CustomerDataState.Success).summary.customer.name)
        assertEquals(2, fakeApi.callCount)
    }

    @Test
    fun `empty user list from API produces failure result`() = runTest {
        val fakeApi = FakeJsonPlaceholderApi(usersToReturn = emptyList())
        val repository = BankingRepositoryImpl(fakeApi, MockAccountsDataSource())

        val result = repository.getAccountSummary()

        assertTrue(result.isFailure)
        assertNotNull(result.exceptionOrNull()?.message)
    }

    @Test
    fun `loadAccountSummaryIfNeeded avoids duplicate API calls while refresh forces reload`() = runTest {
        val fakeApi = FakeJsonPlaceholderApi()
        val sessionRepo = FakeSessionRepository(UserSession(isLoggedIn = true, loginUsername = "testuser"))
        val repository = BankingRepositoryImpl(fakeApi, MockAccountsDataSource())
        val viewModel = BankingViewModel(
            getAccountSummaryUseCase = GetAccountSummaryUseCase(repository),
            logoutUseCase = LogoutUseCase(sessionRepo),
            sessionRepository = sessionRepo,
        )

        viewModel.loadAccountSummaryIfNeeded()
        viewModel.loadAccountSummaryIfNeeded()
        viewModel.loadAccountSummaryIfNeeded()

        assertEquals(1, fakeApi.callCount)

        viewModel.refreshAccountSummary()
        assertEquals(2, fakeApi.callCount)
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    @Test
    fun `logout clears mock session and resets viewModel state`() = runTest {
        val fakeApi = FakeJsonPlaceholderApi()
        val sessionRepo = FakeSessionRepository(UserSession(isLoggedIn = true, loginUsername = "testuser"))
        val repository = BankingRepositoryImpl(fakeApi, MockAccountsDataSource())
        val viewModel = BankingViewModel(
            getAccountSummaryUseCase = GetAccountSummaryUseCase(repository),
            logoutUseCase = LogoutUseCase(sessionRepo),
            sessionRepository = sessionRepo,
        )

        viewModel.loadAccountSummaryIfNeeded()
        assertTrue(viewModel.uiState.value.dataState is CustomerDataState.Success)

        var logoutCallbackInvoked = false
        viewModel.logout { logoutCallbackInvoked = true }

        assertTrue(logoutCallbackInvoked)
        assertFalse(sessionRepo.currentSession.isLoggedIn)
        assertTrue(viewModel.uiState.value.dataState is CustomerDataState.Loading)
    }
}
