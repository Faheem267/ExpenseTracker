# Expense Tracker

A simple Android application for tracking daily income and expenses.

This project was built as a 5-day Android practice sprint using Kotlin, Jetpack Compose, and a small clean-architecture setup. It is offline-first: transactions are stored locally with Room, and the selected currency is stored with Preferences DataStore.

## Features

- Add, edit, and delete income and expense transactions.
- Monthly dashboard with income, expenses, balance, and recent transactions.
- Transaction history with title/note search, type/category filters, and date-range filtering.
- Monthly reports with category-wise expense totals and percentages.
- Currency settings with USD as the default currency.
- Currency selection is persisted and applies across the app.
- Changing the display currency does not convert existing transaction amounts.
- Offline local storage using Room.
- Light and dark theme support.

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- MVVM
- Clean Architecture
- Hilt
- Room
- Preferences DataStore
- Coroutines and Flow
- JUnit

## Project Structure

The app uses a single Gradle module (`:app`). The main package is `com.example.expensetracker`.

```text
com.example.expensetracker/
├── core/        Shared UI theme and money/currency utilities
├── data/        Room entities/DAOs/database, DataStore, mappers, repository implementations
├── domain/      Domain models and repository interfaces
├── feature/     Feature screens and ViewModels (dashboard, transaction, history, reports, settings)
├── di/          Hilt modules
├── ExpenseTrackerApp.kt
└── MainActivity.kt
```

## Setup

1. Clone the repository.
2. Open the project in Android Studio.
3. Let Gradle sync complete.
4. Run the `app` configuration on an emulator or Android device.

Minimum SDK: Android 8.0 (API 26)

## Build and Tests

```powershell
.\gradlew.bat assembleDebug --console=plain
.\gradlew.bat testDebugUnitTest --console=plain
.\gradlew.bat connectedDebugAndroidTest --console=plain
```

## Screenshots

Screenshots captured from a running debug build are in [`docs/screenshots/`](docs/screenshots/).

| Dashboard | History | Reports |
| --- | --- | --- |
| ![Dashboard](docs/screenshots/dashboard.png) | ![History](docs/screenshots/history.png) | ![Reports](docs/screenshots/reports.png) |

| Add transaction | Settings |
| --- | --- |
| ![Add transaction](docs/screenshots/add-transaction.png) | ![Settings](docs/screenshots/settings.png) |

## Notes

- Money is stored as `Long` minor units (no floating-point money storage).
- Transaction dates are stored as ISO-8601 `yyyy-MM-dd` strings.
- The Room schema is version 1 and no destructive migration is used.
- No backend, authentication, sync, or exchange-rate conversion is included.
