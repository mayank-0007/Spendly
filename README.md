# Spendly — Smart Expense Tracker

Spendly is an offline-first native Android personal finance application built with **Java**, **XML layouts**, **Material 3**, and **Room (SQLite)** persistence. Designed around a calm sage-green and warm-cream palette, Spendly helps users track income and expenses in **Indian Rupees (INR / ₹)** using integer-paise precision-safe accounting.

---

## Features

- **Home Dashboard**
  - Available balance, total income, total expenses, monthly spending, and today's spending
  - Monthly budget remaining & daily safe spending limit
  - Active savings goals overview, upcoming bills summary, and recent transactions
  - Unread alerts badge and quick access to notification history
- **Transactions**
  - Add, edit, and delete income and expense transactions
  - Payment methods: Cash, UPI, Debit Card, Credit Card, Bank Transfer
  - Category selection filtered by transaction type, date picker, and optional notes
  - Live keyword search and filters by type, category, and date range (Today, Last 7 Days, This Month)
  - Precision-safe Indian Rupee (`₹`) formatting with Indian numbering system
- **Budgets, Savings Goals & Bills (Plan)**
  - **Budgets**: Overall monthly budget and per-category budgets with progress bars, remaining balance, and 80%+ / over-budget threshold warnings
  - **Savings Goals**: Create, edit, and delete goals with target amounts, deadlines, progress percentage, remaining amount, and contribution tracking
  - **Bills & Subscriptions**: Track recurring bills and subscriptions with weekly, monthly, or yearly schedules, due dates, payment methods, and paid/unpaid status
- **Insights & Analytics**
  - Database-backed custom bar charts for Cashflow Overview (Income vs Expenses vs Savings), Last 7 Days Spending, and Category Breakdown
  - Month-over-month spending comparison, end-of-month expense estimate, top spending categories, and savings/bills summaries
- **Alerts & Notifications**
  - Automatic detection of monthly/category budget warnings (80%+), overspending alerts, upcoming/overdue bills, and savings goal milestones
  - Notification history dialog with mark-as-read and clear-all actions
- **Profile & Settings**
  - User profile name, expected monthly target income, and theme preference (System Default, Light, Dark)
  - Data reset with confirmation dialog and About Spendly dialog

---

## Technology Stack

- **Language**: Java (JDK 17)
- **UI**: Android XML Layouts, Material Components (`com.google.android.material:material:1.12.0`), Custom `Canvas` Bar Charts (`SpendlyBarChartView`)
- **Navigation**: AndroidX Navigation Fragment & UI (`2.8.9`) with `BottomNavigationView`
- **Persistence**: AndroidX Room (`2.6.1`) backed by SQLite
- **Build System**: Gradle 9.1.0, Android Gradle Plugin (AGP) `9.0.1`
- **Testing**: JUnit 4, AndroidX Test Core, Robolectric (`4.14.1`)

---

## Screens & Architecture

The app follows a single-Activity (`MainActivity`) + multi-Fragment architecture with a centralized `Repository` mediating all Room DAO operations and financial calculations:

- `com.spendly.MainActivity` — Hosts `NavHostFragment` and `BottomNavigationView` (`nav_graph.xml`)
- `com.spendly.ui.HomeFragment` — Dashboard overview & alerts entry point
- `com.spendly.ui.TransactionsFragment` — Transaction CRUD, search, and multi-criteria filtering
- `com.spendly.ui.BudgetFragment` — Segmented Plan screen for Budgets, Savings Goals, and Recurring Bills
- `com.spendly.ui.InsightsFragment` — Analytics, comparisons, forecasts, and database-backed charts
- `com.spendly.ui.ProfileFragment` — Profile, theme preferences, alerts history, and data management
- `com.spendly.Repository` — Business logic, budget recalculation, alert generation, and financial calculations
- `com.spendly.CurrencyUtils` — Integer-paise parsing and Indian Rupee (`₹`) formatting

---

## Database Overview

`SpendlyDatabase` (Room SQLite, version 15) defines 8 entities and corresponding DAOs:

1. `user_profile` (`UserProfile` / `UserProfileDao`) — User name, monthly income (paise), theme preference
2. `transactions` (`Transaction` / `TransactionDao`) — Income/expense records in paise, category, payment method, timestamp, notes
3. `category` (`Category` / `CategoryDao`) — Income & expense categories (default categories seeded on first run)
4. `budget` (`Budget` / `BudgetDao`) — Overall (`categoryId = 0`) and category-specific monthly limits and spent totals
5. `savings_goal` (`SavingsGoal` / `SavingsGoalDao`) — Goal name, target & current amounts in paise, deadline, active flag
6. `savings_contribution` (`SavingsContribution` / `SavingsContributionDao`) — Individual contributions linked to goals
7. `recurring_bill` (`RecurringBill` / `RecurringBillDao`) — Bills and subscriptions with weekly/monthly/yearly frequency and paid status
8. `notification_history` (`NotificationHistory` / `NotificationHistoryDao`) — Budget warnings, overspending alerts, bill reminders, and goal milestones

---

## Setup & Build Instructions

### Prerequisites
- **JDK**: Java 17 (e.g., Eclipse Temurin 17.0.21) — required for AGP 9.0.1 compatibility
- **Android SDK**:
  - `compileSdk`: 36
  - `minSdk`: 23
  - `targetSdk`: 35
- Configure `local.properties` with your local Android SDK path:
  ```properties
  sdk.dir=/Users/<your-username>/Library/Android/sdk
  ```

### Build & Run Tests
```bash
export JAVA_HOME=/path/to/jdk-17
./gradlew clean assembleDebug testDebugUnitTest --no-daemon
```

### APK Location & Installation
After a successful debug build, the debug APK is generated at:
```text
app/build/outputs/apk/debug/app-debug.apk
```
To install on a connected Android device or emulator via ADB:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Known Limitations

- Builds a **debug APK** (`app-debug.apk`); release signing keystore is not configured.
- Database operations run synchronously with `.allowMainThreadQueries()` enabled on Room for simplicity in this offline-first app.
- Recurring bill notifications are generated in-app inside `notification_history` rather than scheduled via Android `WorkManager` / system push notifications.
