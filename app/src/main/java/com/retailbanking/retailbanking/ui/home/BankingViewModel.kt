package com.retailbanking.retailbanking.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.retailbanking.retailbanking.domain.model.AccountSummary
import com.retailbanking.retailbanking.domain.model.BankAccount
import com.retailbanking.retailbanking.domain.repository.SessionRepository
import com.retailbanking.retailbanking.domain.usecase.GetAccountSummaryUseCase
import com.retailbanking.retailbanking.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CustomerDataState {
    data object Loading : CustomerDataState
    data class Success(val summary: AccountSummary) : CustomerDataState
    data class Error(val message: String) : CustomerDataState
}

data class BankingUiState(
    val dataState: CustomerDataState = CustomerDataState.Loading,
    val isRefreshing: Boolean = false,
    val sessionUsername: String = "",
    val frozenCardIds: Set<String> = emptySet(),
)

class BankingViewModel(
    private val getAccountSummaryUseCase: GetAccountSummaryUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BankingUiState())
    val uiState: StateFlow<BankingUiState> = _uiState.asStateFlow()

    private var hasAttemptedInitialLoad = false
    private var isRequestInFlight = false

    init {
        viewModelScope.launch {
            sessionRepository.sessionFlow.collect { session ->
                _uiState.update { it.copy(sessionUsername = session.loginUsername) }
            }
        }
    }

    fun loadAccountSummaryIfNeeded() {
        if (hasAttemptedInitialLoad && _uiState.value.dataState is CustomerDataState.Success) {
            return
        }
        if (isRequestInFlight) return
        fetchSummary(isPullToRefresh = false)
    }

    fun refreshAccountSummary() {
        if (isRequestInFlight) return
        val hasExistingData = _uiState.value.dataState is CustomerDataState.Success
        fetchSummary(isPullToRefresh = hasExistingData)
    }

    fun retryLoad() {
        if (isRequestInFlight) return
        fetchSummary(isPullToRefresh = false)
    }

    fun getAccountById(accountId: String): BankAccount? {
        val successState = _uiState.value.dataState as? CustomerDataState.Success ?: return null
        return successState.summary.accounts.firstOrNull { it.id == accountId }
    }

    fun toggleCardFreeze(cardId: String) {
        _uiState.update { state ->
            val updated = if (cardId in state.frozenCardIds) {
                state.frozenCardIds - cardId
            } else {
                state.frozenCardIds + cardId
            }
            state.copy(frozenCardIds = updated)
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            hasAttemptedInitialLoad = false
            isRequestInFlight = false
            _uiState.value = BankingUiState()
            onComplete()
        }
    }

    private fun fetchSummary(isPullToRefresh: Boolean) {
        viewModelScope.launch {
            isRequestInFlight = true
            hasAttemptedInitialLoad = true

            if (isPullToRefresh) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update {
                    it.copy(
                        dataState = CustomerDataState.Loading,
                        isRefreshing = false,
                    )
                }
            }

            val result = getAccountSummaryUseCase()
            result.fold(
                onSuccess = { summary ->
                    _uiState.update {
                        it.copy(
                            dataState = CustomerDataState.Success(summary),
                            isRefreshing = false,
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            dataState = CustomerDataState.Error(
                                message = throwable.message
                                    ?: "Unable to fetch customer data. Please try again.",
                            ),
                            isRefreshing = false,
                        )
                    }
                },
            )
            isRequestInFlight = false
        }
    }

    companion object {
        fun factory(
            getAccountSummaryUseCase: GetAccountSummaryUseCase,
            logoutUseCase: LogoutUseCase,
            sessionRepository: SessionRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BankingViewModel(
                    getAccountSummaryUseCase = getAccountSummaryUseCase,
                    logoutUseCase = logoutUseCase,
                    sessionRepository = sessionRepository,
                ) as T
            }
        }
    }
}
