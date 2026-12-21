# Billing App

Offline-first Android billing application for **Sweets** (wholesale) and **Bakery** (seasonal).

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3), portrait only
- **Navigation:** Navigation Compose
- **Architecture:** MVVM with `StateFlow`, repository layer, manual DI (`AppContainer`)
- **Database:** Room (SQLite, `billing.db`, fully local on device)
- **Async:** Kotlin Coroutines & `Flow`
- **Build:** Gradle Kotlin DSL with KSP
- **SDK:** `minSdk = 26` (Android 8.0), `compileSdk = 35`, `targetSdk = 35`
- **Package:** `com.billing.app` (temporary; can be renamed before release)
- **Language:** English (v1)

## Hard Rules

1. Fully local — no `INTERNET` permission, no cloud service, no analytics/ads SDKs.
2. No login and no PIN.
3. Bills are never deleted; they are cancelled and retained in the record.
4. Bill items snapshot product name, rate, and amount at bill time.
5. All money is stored as integer `Long` paise (no floating point).
6. No GST/tax lines. Output is PDF only (no printing).
7. `sweets` and `bakery` divisions are strictly separated.

## Project Structure

```text
app/src/main/java/com/billing/app/
├── BillingApplication.kt
├── MainActivity.kt
├── AppContainer.kt
├── ui/
│   ├── theme/          (Color, Type, Shape, Theme)
│   ├── navigation/     (AppNavGraph)
│   ├── home/           (HomeScreen)
│   ├── section/
│   ├── customers/
│   ├── products/
│   ├── bills/
│   └── settings/
├── data/
│   ├── entity/
│   ├── dao/
│   └── repository/
├── domain/
├── pdf/
├── share/
├── backup/
└── util/
```

## Dependencies

Matches Section 11 of [tech-stack.md](tech-stack.md) strictly (`core-ktx`, `lifecycle-runtime-ktx`, `lifecycle-viewmodel-compose`, `activity-compose`, `compose-bom`, `compose.ui`, `compose.material3`, `navigation-compose`, `room-runtime`, `room-ktx`, `room-compiler`, `kotlinx-coroutines-android`, plus `junit`, `mockk`, `room-testing`, `androidx.test.ext:junit`).

## Build & Run

Open the folder in Android Studio, or run from terminal with JDK 17/21:

```powershell
.\gradlew.bat assembleDebug
```

## Git Workflow

- `main`: stable, always buildable
- `feature/<name>`: one feature per branch, using Conventional Commits (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`)

