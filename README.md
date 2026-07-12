# PocketFlow: Premium M3 Expense Tracker (Native Android)

Welcome to **PocketFlow** (formerly Expense Tracker), a production-ready, beautiful, and feature-rich offline-first financial management application.

This application has been crafted with **Kotlin** and **Jetpack Compose (Material 3)**. Since the build environment is native Android, we built the app as a high-performance native application. It compiles flawlessly, utilizes modern declarative paradigms, and delivers a highly polished visual experience using a custom dark theme.

---

## 🎨 Visual Identity & Aesthetic Direction

PocketFlow is designed around a **"Warm Obsidian Slate"** aesthetic, utilizing deep slate backgrounds, indigo primary accents, and emerald/coral state highlights to establish an inviting, premium layout with generous negative space:

*   **Obsidian Slate Theme (`0xFF0C0F14`)**: A sleek dark canvas that minimizes eye-strain and showcases charts in vibrant contrast.
*   **Indigo Iris Accent (`0xFF5B67F1`)**: Modern, royal blue branding used for focus elements, primary buttons, and selectors.
*   **Semantic Signifiers**: Emerald Green (`0xFF10B981`) represents Income and safe budget status, while Coral Red (`0xFFEF4444`) signals expenses and over-budget limits.
*   **Adaptive Launcher Icon**: Uses our generated gold-and-indigo finance coin silhouette inside Material You adaptive wrappers.

---

## 🚀 Core Features & Architectural Mapping

The app implements all of your requested features in a highly modular Kotlin/Compose structure:

1.  **Beautiful Dashboard (`DashboardScreen.kt`)**: Renders Total Balance, Income, and Expense summaries over selected filters (Today, This Week, This Month, Custom).
2.  **Date & Filter system**: Integrates live text search and calendar timeframe selectors.
3.  **Local Room SQLite Database (`ExpenseDatabase.kt`)**: Reactive `Flow`-based architecture. Any transaction added, updated, or deleted immediately pushes UI recomposition.
4.  **Custom Canvas Charts (`InteractivePieChart.kt` & `WeeklyBarChart.kt`)**: Avoids rigid external web-charts. Fully drawn on Android Canvas, utilizing custom linear sweeps and rounded bar cylinders with loading scale animations.
5.  **Budget System (`BudgetProgressBar.kt`)**: Displays custom category-specific limits, warning indicators (Green -> Amber -> Red), and pops up immediate Alert Dialogs when limits are overrun.
6.  **Secure Local Encryption (`ExpenseRepository.kt`)**: Implements symmetric local XOR obfuscation hooks that encrypt transaction details before database saving, keeping offline details private.
7.  **CSV Backup Recovery (`SettingsScreen.kt`)**: Generates structured CSV dumps of your SQLite data. Copy your backup string instantly or paste a past backup to completely restore your transaction history reactively!
8.  **AdMob Simulators (`AdMobPlaceholder.kt`)**: Integrates real test IDs from Google Mobile Ads documentation:
    *   **Banner Ads Test ID**: `ca-app-pub-3940256099942544/6300978111`
    *   **Interstitial Ads Test ID**: `ca-app-pub-3940256099942544/1033173712`
    *   Provides full-screen mock interstitial ads with active close count-downs so you can preview the advertising experience.
9.  **Visual Polish & Empty States**: Emojis paired with helpful onboarding guidelines render automatically when charts or histories are empty, providing excellent first-launch UX.

---

## 📂 Code Organization

The code is strictly organized according to native Android **MVVM & Clean Architecture** guidelines:

```
app/src/main/java/com/example/
│
├── data/                             # Data Layer (Offline Storage)
│   ├── ExpenseDatabase.kt            # Room entities (Transaction, Budget), DAOs & AppDatabase
│   └── ExpenseRepository.kt          # Repo class: XOR encryption & CSV backup parsers
│
├── ui/                               # Presentation Layer
│   ├── components/                   # Custom UI Widgets & Simulators
│   │   ├── InteractivePieChart.kt    # Custom Canvas sweep-arc pie representation
│   │   ├── WeeklyBarChart.kt         # Custom Canvas rounded vertical bar cylinder representation
│   │   ├── BudgetProgressBar.kt      # Color-changing linear budget indicators
│   │   └── AdMobPlaceholder.kt       # AdMob Banner & Interstitial simulators (with Test IDs)
│   │
│   ├── screens/                      # Compose Full-Screen Composables
│   │   ├── DashboardScreen.kt        # Balance summary, history list, search & filters
│   │   ├── AddEditTransactionScreen.kt # Income/Expense toggler, inputs, DatePicker & Crypto switch
│   │   ├── StatisticsScreen.kt       # Visual charts & budget limits manager
│   │   └── SettingsScreen.kt         # Currency selectors, theme managers & backup tools
│   │
│   └── theme/                        # Material 3 Styles
│       ├── Color.kt                  # Obsidian slate color palettes
│       ├── Theme.kt                  # MaterialTheme light/dark configurations
│       └── Type.kt                   # Typography settings
│
└── MainActivity.kt                   # Entry Point & Navigation Controller
```

---

## 🛠️ How to transition to Production Release

When you are ready to publish PocketFlow on the Google Play Store:

1.  **Add AdMob Library**:
    In your `app/build.gradle.kts` dependencies block, add:
    ```kotlin
    implementation("com.google.android.gms:play-services-ads:23.0.0")
    ```
2.  **Replace Test Ad IDs**:
    Open `/app/src/main/java/com/example/ui/components/AdMobPlaceholder.kt` and replace the test IDs with your production IDs obtained from your [AdMob Console](https://apps.admob.com/):
    ```kotlin
    object AdMobConfig {
        const val BANNER_RELEASE_ID = "ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY"
        const val INTERSTITIAL_RELEASE_ID = "ca-app-pub-AAAAAAAAAAAAAAAA/BBBBBBBBBB"
    }
    ```
3.  **Generate Release APK**:
    Use the AI Studio settings menu to export as a ZIP or compile the production APK.

*Have fun managing your personal wealth with PocketFlow!* 🚀
