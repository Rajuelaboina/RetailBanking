package com.retailbanking.retailbanking.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.retailbanking.retailbanking.R
import com.retailbanking.retailbanking.di.AppContainer
import com.retailbanking.retailbanking.ui.cards.CardDetailsScreen
import com.retailbanking.retailbanking.ui.cards.CardsScreen
import com.retailbanking.retailbanking.ui.cards.mockBankCards
import com.retailbanking.retailbanking.ui.home.AccountDetailsScreen
import com.retailbanking.retailbanking.ui.home.BankingUiState
import com.retailbanking.retailbanking.ui.home.BankingViewModel
import com.retailbanking.retailbanking.ui.home.HomeScreen
import com.retailbanking.retailbanking.ui.login.LoginScreen
import com.retailbanking.retailbanking.ui.login.LoginViewModel
import com.retailbanking.retailbanking.ui.payments.PaymentsScreen
import com.retailbanking.retailbanking.ui.profile.ProfileScreen
import com.retailbanking.retailbanking.ui.splash.SplashScreen

object RetailBankRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val MAIN = "main"

    const val TAB_HOME = "tab_home"
    const val TAB_PAYMENTS = "tab_payments"
    const val TAB_CARDS = "tab_cards"
    const val TAB_PROFILE = "tab_profile"

    const val ACCOUNT_DETAILS_PATTERN = "account_details/{accountId}"
    const val ARG_ACCOUNT_ID = "accountId"

    const val CARD_DETAILS_PATTERN = "card_details/{cardId}"
    const val ARG_CARD_ID = "cardId"

    fun accountDetailsRoute(accountId: String): String = "account_details/$accountId"
    fun cardDetailsRoute(cardId: String): String = "card_details/$cardId"
}

enum class BottomNavTab(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME(
        route = RetailBankRoutes.TAB_HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_tab_home",
    ),
    PAYMENTS(
        route = RetailBankRoutes.TAB_PAYMENTS,
        labelRes = R.string.nav_payments,
        selectedIcon = Icons.Filled.SwapHoriz,
        unselectedIcon = Icons.Outlined.SwapHoriz,
        testTag = "nav_tab_payments",
    ),
    CARDS(
        route = RetailBankRoutes.TAB_CARDS,
        labelRes = R.string.nav_cards,
        selectedIcon = Icons.Filled.CreditCard,
        unselectedIcon = Icons.Outlined.CreditCard,
        testTag = "nav_tab_cards",
    ),
    PROFILE(
        route = RetailBankRoutes.TAB_PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_tab_profile",
    ),
}

@Composable
fun RetailBankAppNavHost(
    appContainer: AppContainer,
    isSessionReady: Boolean,
    isLoggedIn: Boolean,
    modifier: Modifier = Modifier,
) {
    val rootNavController = rememberNavController()

    val bankingViewModel: BankingViewModel = viewModel(
        factory = BankingViewModel.factory(
            getAccountSummaryUseCase = appContainer.getAccountSummaryUseCase,
            logoutUseCase = appContainer.logoutUseCase,
            sessionRepository = appContainer.sessionRepository,
        ),
    )

    NavHost(
        navController = rootNavController,
        startDestination = RetailBankRoutes.SPLASH,
        modifier = modifier.fillMaxSize(),
    ) {
        composable(RetailBankRoutes.SPLASH) {
            SplashScreen(
                isSessionReady = isSessionReady,
                onSplashFinished = {
                    val destination = if (isLoggedIn) {
                        RetailBankRoutes.MAIN
                    } else {
                        RetailBankRoutes.LOGIN
                    }
                    rootNavController.navigate(destination) {
                        popUpTo(RetailBankRoutes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(RetailBankRoutes.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel(
                factory = LoginViewModel.factory(appContainer.validateAndLoginUseCase),
            )
            val loginUiState by loginViewModel.uiState.collectAsStateWithLifecycle()

            LoginScreen(
                uiState = loginUiState,
                onUsernameChange = loginViewModel::onUsernameChange,
                onPasswordChange = loginViewModel::onPasswordChange,
                onTogglePasswordVisibility = loginViewModel::onTogglePasswordVisibility,
                onLoginClick = loginViewModel::onLoginClick,
                onLoginSuccess = {
                    loginViewModel.onLoginSuccessConsumed()
                    rootNavController.navigate(RetailBankRoutes.MAIN) {
                        popUpTo(RetailBankRoutes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(RetailBankRoutes.MAIN) {
            AuthenticatedMainShell(
                bankingViewModel = bankingViewModel,
                onLoggedOut = {
                    rootNavController.navigate(RetailBankRoutes.LOGIN) {
                        popUpTo(RetailBankRoutes.MAIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
    }
}

@Composable
private fun AuthenticatedMainShell(
    bankingViewModel: BankingViewModel,
    onLoggedOut: () -> Unit,
) {
    val tabNavController = rememberNavController()
    val bankingUiState by bankingViewModel.uiState.collectAsStateWithLifecycle()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelTab = BottomNavTab.entries.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    LaunchedEffect(Unit) {
        bankingViewModel.loadAccountSummaryIfNeeded()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        if (useNavigationRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (isTopLevelTab) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.safeDrawing,
                    ) {
                        BottomNavTab.entries.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.route == tab.route
                            } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tabNavController, tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    modifier = Modifier.weight(1f),
                ) { innerPadding ->
                    AuthenticatedTabNavHost(
                        tabNavController = tabNavController,
                        bankingViewModel = bankingViewModel,
                        bankingUiState = bankingUiState,
                        onLoggedOut = onLoggedOut,
                        modifier = Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding),
                    )
                }
            }
        } else {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (isTopLevelTab) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                            modifier = Modifier.testTag("bottom_navigation_bar"),
                        ) {
                            BottomNavTab.entries.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == tab.route
                                } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tabNavController, tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) {
                                                tab.selectedIcon
                                            } else {
                                                tab.unselectedIcon
                                            },
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                AuthenticatedTabNavHost(
                    tabNavController = tabNavController,
                    bankingViewModel = bankingViewModel,
                    bankingUiState = bankingUiState,
                    onLoggedOut = onLoggedOut,
                    modifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedTabNavHost(
    tabNavController: NavHostController,
    bankingViewModel: BankingViewModel,
    bankingUiState: BankingUiState,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = tabNavController,
        startDestination = RetailBankRoutes.TAB_HOME,
        modifier = modifier.fillMaxSize(),
    ) {
        composable(RetailBankRoutes.TAB_HOME) {
            HomeScreen(
                uiState = bankingUiState,
                onRefresh = bankingViewModel::refreshAccountSummary,
                onRetry = bankingViewModel::retryLoad,
                onAccountClick = { account ->
                    tabNavController.navigate(RetailBankRoutes.accountDetailsRoute(account.id))
                },
            )
        }

        composable(RetailBankRoutes.TAB_PAYMENTS) {
            PaymentsScreen()
        }

        composable(RetailBankRoutes.TAB_CARDS) {
            CardsScreen(
                uiState = bankingUiState,
                onCardClick = { cardId ->
                    tabNavController.navigate(RetailBankRoutes.cardDetailsRoute(cardId))
                },
            )
        }

        composable(RetailBankRoutes.TAB_PROFILE) {
            ProfileScreen(
                uiState = bankingUiState,
                onRetry = bankingViewModel::retryLoad,
                onLogoutClick = {
                    bankingViewModel.logout(onComplete = onLoggedOut)
                },
            )
        }

        composable(
            route = RetailBankRoutes.ACCOUNT_DETAILS_PATTERN,
            arguments = listOf(
                navArgument(RetailBankRoutes.ARG_ACCOUNT_ID) { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val accountId = backStackEntry.arguments?.getString(RetailBankRoutes.ARG_ACCOUNT_ID).orEmpty()
            AccountDetailsScreen(
                account = bankingViewModel.getAccountById(accountId),
                onNavigateBack = { tabNavController.popBackStack() },
            )
        }

        composable(
            route = RetailBankRoutes.CARD_DETAILS_PATTERN,
            arguments = listOf(
                navArgument(RetailBankRoutes.ARG_CARD_ID) { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val cardId = backStackEntry.arguments?.getString(RetailBankRoutes.ARG_CARD_ID).orEmpty()
            val linkedAccountId = mockBankCards.firstOrNull { it.id == cardId }?.linkedAccountId
            CardDetailsScreen(
                cardId = cardId,
                uiState = bankingUiState,
                linkedAccount = linkedAccountId?.let { bankingViewModel.getAccountById(it) },
                isFrozen = cardId in bankingUiState.frozenCardIds,
                onToggleFreeze = { bankingViewModel.toggleCardFreeze(cardId) },
                onNavigateBack = { tabNavController.popBackStack() },
            )
        }
    }
}

private fun navigateToTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
