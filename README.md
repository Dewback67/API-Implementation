# TipsAudit Betting Info App

Professional Android application built with **Kotlin**, **Jetpack Compose**, **Retrofit**, and **Clean Architecture light / MVVM**, designed for sports betting intelligence (Value Bets, Fair Odds, and Bookmaker Margins).

---

## APIs Used

1. **TipsAudit (Football Fair-Odds API)**
   - **Base URL:** `https://tipsaudit.com/api/v1`
   - **Authentication:** None required (Free Public API)
   - **Endpoints:** `/predictions`, `/margins`
   - **Attribution:** Displayed prominently in the UI as required.

2. **SportAPI**
   - **Base URL:** `https://sportapi.ai/api`
   - **Authentication:** Requires `X-Api-Key` header.

---

## Configuration & SportAPI Key

To configure your SportAPI key:
1. Open `AppContainer.kt` located at `app/src/main/java/com/example/api_implementacion/di/AppContainer.kt`.
2. Replace `"TU_API_KEY"` with your actual SportAPI key.
   ```kotlin
   private val sportApiInterceptor = Interceptor { chain ->
       val original = chain.request()
       val request = original.newBuilder()
           .header("X-Api-Key", "YOUR_ACTUAL_API_KEY")
           .method(original.method, original.body)
           .build()
       chain.proceed(request)
   }
   ```

---

## Architecture

- **Data Layer:** `TipsAuditApiService`, `SportApiService`, DTOs, Mappers (`BettingMapper`), and `BettingRepository` (coordinating both APIs).
- **Domain / Presentation Layer:** `BettingViewModel`, Jetpack Compose Screens (`HomeScreen`, `MatchDetailScreen`, `MarginsScreen`), Material 3 Dark Theme.
- **Dependency Injection:** Manual DI via `AppContainer`.

---

## How to Run

1. Open the project in Android Studio (AGP 9.x compatible).
2. Sync project with Gradle files.
3. Run the app on an Android Emulator or physical device (API 24+).
