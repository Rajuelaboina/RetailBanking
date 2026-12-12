package com.retailbanking.retailbanking.di

import android.content.Context
import com.retailbanking.retailbanking.data.local.DataStoreSessionRepository
import com.retailbanking.retailbanking.data.local.MockAccountsDataSource
import com.retailbanking.retailbanking.data.remote.JsonPlaceholderApi
import com.retailbanking.retailbanking.data.remote.NetworkModule
import com.retailbanking.retailbanking.data.repository.BankingRepositoryImpl
import com.retailbanking.retailbanking.data.repository.MockAuthRepository
import com.retailbanking.retailbanking.domain.repository.AuthRepository
import com.retailbanking.retailbanking.domain.repository.BankingRepository
import com.retailbanking.retailbanking.domain.repository.SessionRepository
import com.retailbanking.retailbanking.domain.usecase.GetAccountSummaryUseCase
import com.retailbanking.retailbanking.domain.usecase.LogoutUseCase
import com.retailbanking.retailbanking.domain.usecase.ValidateAndLoginUseCase

class AppContainer(context: Context) {

    private val api: JsonPlaceholderApi by lazy {
        NetworkModule.createApi()
    }

    private val mockAccountsDataSource: MockAccountsDataSource by lazy {
        MockAccountsDataSource()
    }

    val authRepository: AuthRepository by lazy {
        MockAuthRepository()
    }

    val sessionRepository: SessionRepository by lazy {
        DataStoreSessionRepository(context.applicationContext)
    }

    val bankingRepository: BankingRepository by lazy {
        BankingRepositoryImpl(
            api = api,
            mockAccountsDataSource = mockAccountsDataSource,
            sessionRepository = sessionRepository,
        )
    }

    val validateAndLoginUseCase: ValidateAndLoginUseCase by lazy {
        ValidateAndLoginUseCase(
            authRepository = authRepository,
            sessionRepository = sessionRepository,
        )
    }

    val getAccountSummaryUseCase: GetAccountSummaryUseCase by lazy {
        GetAccountSummaryUseCase(bankingRepository = bankingRepository)
    }

    val logoutUseCase: LogoutUseCase by lazy {
        LogoutUseCase(sessionRepository = sessionRepository)
    }
}
