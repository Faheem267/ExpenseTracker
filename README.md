# Expense Tracker

A simple Android app for keeping track of daily income and expenses.

I'm building this project to practice modern Android development and improve my skills in Kotlin, Jetpack Compose, and application architecture.

The goal is to build an offline-first expense tracker where users can manage their transactions and get a clear picture of their monthly spending.

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- MVVM
- Clean Architecture
- Hilt
- Coroutines & Flow
- Room (planned)
- DataStore (planned)

## Planned Features

- Add income and expense transactions
- Edit and delete transactions
- Organize transactions by category
- View monthly income, expenses, and balance
- Search and filter transaction history
- View spending reports
- Switch between light and dark themes
- Store data locally so the app works offline

## Project Structure

The project uses a single app module. Packages are organized by responsibility to keep the code easy to understand and maintain.

```text
com.yourname.expensetracker/
├── core/
├── data/
├── domain/
├── feature/
│   ├── dashboard/
│   ├── transaction/
│   ├── history/
│   ├── reports/
│   └── settings/
├── di/
├── ExpenseTrackerApp.kt
└── MainActivity.kt
```

## Development Progress

I'm building this app over five working days, with each day focused on a specific part of the application.

- [x] Day 1 – Initial project setup, Hilt configuration, and package structure
- [ ] Day 2 – Database and data layer
- [ ] Day 3 – Transaction management
- [ ] Day 4 – Dashboard, history, and reports
- [ ] Day 5 – Testing, bug fixes, and final improvements

## Getting Started

1. Clone the repository.
2. Open the project in Android Studio.
3. Wait for Gradle sync to finish.
4. Run the app on an emulator or Android device.

Minimum SDK: Android 8.0 (API 26)

## Screenshots

I'll add screenshots here as the app UI is completed.

---

This project is a work in progress.
