# retailbanking — Simplified Retail Banking Android App

A simplified Retail Banking Android application built with **Kotlin**, **Jetpack Compose**, **Clean Architecture + MVVM**, **Retrofit + Moshi**, **Jetpack Navigation**, and **DataStore**, demonstrating clean separation of concerns, testability, public REST API integration, and Material 3 adaptive design.

> **Disclaimer:** This is a technical demonstration project and **not** a production banking application. Authentication and banking balances are locally mocked. Do not enter real banking credentials.

---

## Features Implemented

### Core Requirements
- **Splash Screen (Task 1):** Uses Android's official `androidx.core:core-splashscreen` launch theme seamlessly transitioning into a branded animated Sterling Bank splash screen before routing to Login (or directly to Home if an active mock session exists).
- **Login Screen (Task 2):** Username and password fields with password visibility toggle, required/length validation, inline field errors, invalid-credential error banner, and a convenience **Use Demo** helper (`testuser` / `Password123`). Passwords are never persisted.
- **Home Screen – Account Summary (Task 3):**
  - Fetches live customer data from `GET https://jsonplaceholder.typicode.com/users` and displays the first returned user (`name`, `@username`, `email`).
  - Displays three locally mocked GBP accounts (`Current Account **** 1234 — £5,250.00`, `Savings Account **** 5678 — £12,750.00`, `Credit Card **** 9012 — £1,200.00`) plus combined total balance (`£19,200.00`).
  - Dedicated loading indicator and meaningful error recovery UI.
- **Bottom Navigation Bar (Task 4):**
  - Four tabs after login: **Home**, **Payments** (placeholder preview), **Cards** (visual card preview linked to customer name), and **Profile** (full customer details + Logout).
  - Preserves tab state (`saveState` / `restoreState` / `launchSingleTop`) and hoists `BankingViewModel` at the authenticated root so switching tabs does not recreate screens or repeat API calls.

### Bonus Requirements Implemented
- **Logout:** Confirmation dialog on Profile tab clears the local DataStore session, resets ViewModel state, and returns to Login.
- **Pull to Refresh:** Material 3 `PullToRefreshBox` + header refresh action reload customer data on demand.
- **Account Details:** Tapping any account card opens a dedicated details view with masked number, sort code/limit, terms, and mock recent transactions.
- **Error Recovery:** Clear error state with a Retry action when the network request fails.
- **Session Management:** Persists only a non-sensitive `isLoggedIn` flag and `loginUsername` in Preferences DataStore (passwords are cleared immediately from UI state and never stored).
- **Dark Mode & Adaptive Layout:** Full Material 3 Light/Dark system theme support (`SterlingBankTheme`), edge-to-edge insets, and automatic switching between `NavigationBar` (compact) and `NavigationRail` (expanded screens ≥ 600dp).
- **Accessibility:** Descriptive `contentDescription`s, semantic headings, ≥ 48dp touch targets, and `testTag` identifiers.
- **Unit & Compose UI Tests:** JVM unit tests for login validation, API success/failure, caching, refresh, and logout, plus a Robolectric Compose UI test for the login journey.

---

## Architecture

The project follows **Clean Architecture** layered with **MVVM** and **Unidirectional Data Flow (UDF)**:

```text
app/src/main/java/com/retailbanking/retailbanking/
├── domain/
│   ├── model/         # Pure Kotlin models (Customer, BankAccount, AccountSummary, AuthResult)
│   ├── repository/    # Repository interfaces (AuthRepository, BankingRepository, SessionRepository)
│   └── usecase/       # Business logic (ValidateAndLoginUseCase, GetAccountSummaryUseCase, LogoutUseCase)
├── data/
│   ├── remote/        # Retrofit JsonPlaceholderApi, Moshi DTOs, UserMapper, NetworkModule
│   ├── local/         # MockAccountsDataSource, DataStoreSessionRepository
│   └── repository/    # MockAuthRepository, BankingRepositoryImpl
├── di/
│   └── AppContainer.kt # Manual constructor-injection container owned by SterlingBankApplication
└── ui/
    ├── theme/         # Material 3 Light/Dark ColorScheme, custom bundled Typography, Shapes
    ├── splash/        # SplashScreen
    ├── login/         # LoginViewModel, LoginScreen
    ├── home/          # BankingViewModel, HomeScreen, AccountDetailsScreen
    ├── payments/      # PaymentsScreen (placeholder)
    ├── cards/         # CardsScreen (placeholder)
    ├── profile/       # ProfileScreen (customer details + logout)
    └── navigation/    # SterlingAppNavHost & adaptive BottomNavigation / NavigationRail shell
```

### Technical Decisions
- **Jetpack Compose + Material 3:** Declarative UI with clean state hoisting, reactive `StateFlow` collection (`collectAsStateWithLifecycle`), and easy UI testing via `composeTestRule`.
- **Retrofit + OkHttp + Moshi (KSP codegen):** Type-safe HTTP client with compile-time JSON adapters (no reflection overhead) and clean error mapping for `IOException` / `HttpException`.
- **Manual Constructor DI (`AppContainer`):** Keeps dependency wiring explicit, lightweight, and immediately testable with simple fakes without KAPT/Hilt build overhead. For a larger multi-module production banking app, migrating `AppContainer` bindings to Hilt is straightforward because all ViewModels and UseCases already use constructor injection.
- **Preferences DataStore:** Asynchronous, coroutine-native storage for the non-sensitive mock session flag (`is_logged_in`, `login_username`).
- **Fakes over Heavy Mocks in Tests:** Hand-written `FakeJsonPlaceholderApi` and `FakeSessionRepository` keep unit and Robolectric Compose UI tests deterministic, fast, and decoupled from internal implementation details.

---

## Demo Credentials

- **Username:** `Rajuelaboina`
- **Password:** `Password123`

---

## Build, Run & Test

### Prerequisites
- Android Studio Ladybug / Meerkat or newer
- JDK 11+
- Android SDK 36 (minimum supported API 24)

### Local Setup (`debug.keystore`)
Because `debug.keystore` is excluded from Git (`.gitignore`), generate it once in the project root before building locally in Android Studio:

```bash
keytool -genkey -v -keystore debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
```

Alternatively, copy Android Studio's existing default debug keystore (`%USERPROFILE%\.android\debug.keystore` on Windows or `~/.android/debug.keystore` on macOS/Linux) into the project root directory.

### Commands
```bash
# Assemble debug APK
./gradlew :app:assembleDebug

# Run all JVM unit tests and Robolectric Compose UI tests
./gradlew :app:testDebugUnitTest
```

---

## Known Limitations
- **Mock Authentication & Balances:** Login checks fixed demo credentials (`testuser` / `Password123`), and account balances/transactions are statically mocked because JSONPlaceholder only supplies user profile objects.
- **No Real Payment or Card Actions:** Payments and Cards screens intentionally serve as read-only preview placeholders.
- **Single Customer Selection:** Per requirements, the app selects the first user returned by `GET /users` (`Leanne Graham`).
- **No Offline Customer Cache:** Customer details require network connectivity on initial load; pull-to-refresh or Retry recovers when connectivity returns.
