package com.retailbanking.retailbanking.fakes

import com.retailbanking.retailbanking.data.remote.AddressDto
import com.retailbanking.retailbanking.data.remote.CompanyDto
import com.retailbanking.retailbanking.data.remote.JsonPlaceholderApi
import com.retailbanking.retailbanking.data.remote.UserDto
import com.retailbanking.retailbanking.domain.model.UserSession
import com.retailbanking.retailbanking.domain.repository.SessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

class FakeSessionRepository(
    initialSession: UserSession = UserSession(),
) : SessionRepository {

    private val state = MutableStateFlow(initialSession)
    override val sessionFlow: Flow<UserSession> = state.asStateFlow()

    val currentSession: UserSession
        get() = state.value

    override suspend fun saveSession(username: String) {
        state.value = UserSession(isLoggedIn = true, loginUsername = username)
    }

    override suspend fun clearSession() {
        state.value = UserSession(isLoggedIn = false, loginUsername = "")
    }
}

class FakeJsonPlaceholderApi(
    var usersToReturn: List<UserDto> = listOf(samplePrimaryUserDto()),
    var exceptionToThrow: Throwable? = null,
) : JsonPlaceholderApi {

    var callCount: Int = 0
        private set

    override suspend fun getUsers(): List<UserDto> {
        callCount += 1
        exceptionToThrow?.let { throw it }
        return usersToReturn
    }

    companion object {
        fun samplePrimaryUserDto(): UserDto = UserDto(
            id = 1,
            name = "Leanne Graham",
            username = "Bret",
            email = "Sincere@april.biz",
            phone = "1-770-736-8031 x56442",
            website = "hildegard.org",
            address = AddressDto(
                street = "Kulas Light",
                suite = "Apt. 556",
                city = "Gwenborough",
                zipcode = "92998-3874",
            ),
            company = CompanyDto(
                name = "Romaguera-Crona",
                catchPhrase = "Multi-layered client-server neural-net",
            ),
        )
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
