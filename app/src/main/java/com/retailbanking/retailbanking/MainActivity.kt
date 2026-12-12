package com.retailbanking.retailbanking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.retailbanking.retailbanking.domain.model.UserSession
import com.retailbanking.retailbanking.ui.navigation.SterlingAppNavHost
import com.retailbanking.retailbanking.ui.theme.SterlingBankTheme
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as SterlingBankApplication).appContainer

        setContent {
            val sessionState by appContainer.sessionRepository.sessionFlow
                .map<UserSession, SessionLoadState> { SessionLoadState.Loaded(it) }
                .collectAsStateWithLifecycle(initialValue = SessionLoadState.Loading)

            val isSessionReady = sessionState is SessionLoadState.Loaded
            val isLoggedIn = (sessionState as? SessionLoadState.Loaded)?.session?.isLoggedIn == true

            SterlingBankTheme {
                SterlingAppNavHost(
                    appContainer = appContainer,
                    isSessionReady = isSessionReady,
                    isLoggedIn = isLoggedIn,
                )
            }
        }
    }
}

private sealed interface SessionLoadState {
    data object Loading : SessionLoadState
    data class Loaded(val session: UserSession) : SessionLoadState
}
