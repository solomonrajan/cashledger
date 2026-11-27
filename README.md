<div align="center">

<img src="pictures/icon.png" width="200" alt="App Icon">

# Cash Ledger

An expense and budget tracker for Android that keeps your money on your own phone.

[![License: GPLv3](https://img.shields.io/badge/license-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0.html)
[![GitHub release](https://img.shields.io/github/v/release/solomonrajan/cashledger)](https://github.com/solomonrajan/cashledger/releases/latest)
[![Kotlin Migration](https://img.shields.io/badge/Kotlin_Migration-100%25-success?logo=kotlin&logoColor=white)](KOTLIN_MIGRATION.mdx)
[![Android API](https://img.shields.io/badge/Android-API_24%2B-3DDC84?logo=android&logoColor=white)](app/build.gradle.kts)

[<img src="https://raw.githubusercontent.com/rubenpgrady/get-it-on-github/refs/heads/main/get-it-on-github.png" alt="Get it on GitHub" height="70">](https://github.com/solomonrajan/cashledger/releases/latest)

</div>

Cash Ledger tracks what you spend and what you have, across as many wallets as you keep. It runs with no network connection and asks for no account. [PRIVACY.md](PRIVACY.md) lists every way data leaves the app.

The GitHub Actions build is reproducible and carries the developer signature, so the APK attached to each [release](https://github.com/solomonrajan/cashledger/releases) can be installed directly and safely.

<div align="center">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/02_transactions.png" width="24%">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/03_overview.png" width="24%">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/04_budgets.png" width="24%">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/05_add_transaction.png" width="24%">
</div>

## 📑 Table of Contents

| Section                                                      | Description                                        |
| ------------------------------------------------------------ | -------------------------------------------------- |
| [✨ What it does](#what-it-does)                             | Features and capabilities of Cash Ledger           |
| [🗺️ App Blueprint](#app-blueprint)                           | UI/UX Flow and Navigation Map                      |
| [📱 App Pages](#app-pages)                                   | List of screens in the application                 |
| [💻 Technology Stack](#technology-stack)                     | Languages, frameworks, and architecture used       |
| [🔄 Coming from Tallybook](#coming-from-tallybook)           | Information for users migrating from Tallybook     |
| [📚 Docs](#docs)                                             | Documentation, guides, and privacy policy          |
| [🛠️ Build from source](#build-from-source)                   | Instructions to build the app from source          |
| [🤝 Contributing](#contributing)                             | How to contribute to the project                   |
| [🙏 Credits and Acknowledgment](#credits-and-acknowledgment) | People and projects that made Cash Ledger possible |

## ✨ What it does

- **Wallets.** Keep as many as you need, each in its own currency.
- **Categories.** Group spending into categories and subcategories, and open a category total into the ones underneath it.
- **Budgets.** Set a limit for a period, cover more than one category with it, and let it repeat into the next period on its own.
- **Recurring transactions.** Post on a schedule you set, including transfers between wallets.
- **Debts and savings goals.** Track what you owe, what you are owed, and what you are putting aside.
- **Reports.** See a period's income and spending, with charts by category.
- **Calendar.** A day strip marks the days that have transactions.
- **Widget.** A home screen widget shows one wallet's balance.
- **Backup.** Write to a local folder, to your own WebDAV server such as Nextcloud or a NAS, or through Android's own backup.
- **Import and export.** CSV in, and CSV, XLS or PDF out, plus the older Tallybook backup file.
- **Lock.** An optional PIN, pattern or fingerprint when the app opens.

## 🗺️ App Blueprint

The following diagram illustrates the primary user flows and navigation structure within Cash Ledger:

```mermaid
flowchart TD
    A[Launch App / Lock Screen] --> B[Home / Overview]
    B --> C[Transactions List]
    B --> D[Add Transaction / Transfer]
    B --> E[Wallets / Accounts]
    B --> F[Budgets]
    B --> G[Reports / Statistics]
    B --> H[Settings]

    C --> C1[Transaction Details]
    C --> C2[Edit / Delete]

    E --> E1[Add / Edit Wallet]
    E --> E2[Wallet Transfer]

    F --> F1[Create / Edit Budget]
    F --> F2[Budget Details]

    H --> H1[Backup & Restore]
    H --> H2[Categories Management]
    H --> H3[Security / PIN Lock]
```

## 📱 App Pages

Here is a complete breakdown of every page, screen, panel, dialog, base template, and widget file in the app (140 files across Activities, Fragments, Settings panels, Dialogs, and Home Screen Widgets), including the repository path and purpose of each file:

### Core, Navigation & Security Pages

| File | Path | Purpose |
| ---- | ---- | ------- |
| `LauncherActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/LauncherActivity.kt` | App startup entry point handling first-start tutorial routing, legacy edition migration, dynamic shortcuts, and launching `MainActivity` or `LockActivity`. |
| `MainActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/MainActivity.kt` | Main dashboard hosting the Material 3 navigation drawer, Compose wallet-switcher header, and active section fragment. |
| `TutorialActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/TutorialActivity.kt` | Multi-slide onboarding walkthrough built with `AppIntro2` for new users. |
| `LockActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/LockActivity.kt` | Security lock screen supporting PIN, pattern sequence, and biometric/fingerprint unlock and configuration. |
| `DrawerController.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/DrawerController.kt` | Controller interface extending `ToolbarController` so hosted fragments can lock or unlock the navigation drawer. |
| `ToolbarController.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/ToolbarController.kt` | Controller interface allowing hosted fragments to register their primary `Toolbar` with the parent activity. |

### Lists, Overviews & Detail Host Activities

| File | Path | Purpose |
| ---- | ---- | ------- |
| `TransactionListActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/TransactionListActivity.kt` | Standalone multi-panel activity hosting `TransactionMultiPanelFragment` filtered by entity or date range. |
| `WalletListActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/WalletListActivity.kt` | Standalone multi-panel activity hosting `WalletMultiPanelFragment` to view and manage wallets. |
| `CalendarActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/CalendarActivity.kt` | Standalone multi-panel activity hosting `CalendarMultiPanelFragment` to browse transactions by calendar day. |
| `SearchActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/SearchActivity.kt` | Standalone multi-panel activity hosting `SearchMultiPanelFragment` for live, field-filtered transaction search. |
| `MapActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/MapActivity.kt` | Displays all saved places on an interactive map (`MapViewWrapper`) with info-window navigation. |
| `PeriodDetailActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/PeriodDetailActivity.kt` | Tabbed view-pager activity showing net summary, income flow, and expense flow for a selected date range. |
| `CurrencyListActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/CurrencyListActivity.kt` | Searchable currency manager and picker list supporting creating and editing custom currencies. |

### Creation & Editing Pages

| File | Path | Purpose |
| ---- | ---- | ------- |
| `NewEditItemActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditItemActivity.kt` | Abstract base form activity handling `NEW_ITEM`/`EDIT_ITEM` modes, save menu action, and input validation. |
| `NewEditTransactionActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditTransactionActivity.kt` | Form screen for creating or editing transactions with categories, split parts, wallet, date, event, place, people, and attachments. |
| `NewEditTransferActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditTransferActivity.kt` | Form screen for creating or editing transfers between two wallets including optional transfer fee/tax and metadata. |
| `NewEditWalletActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditWalletActivity.kt` | Form screen for creating or editing a wallet's name, icon, currency, initial balance, total inclusion, and archive state. |
| `NewEditCategoryActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditCategoryActivity.kt` | Form screen for creating or editing an income/expense category or subcategory, icon, parent category, and report flag. |
| `NewEditBudgetActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditBudgetActivity.kt` | Form screen for creating or editing a budget limit, type, covered categories, wallets, and date period. |
| `NewEditDebtActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditDebtActivity.kt` | Form screen for creating or editing a debt or credit with amount, dates, wallet, people, and place. |
| `NewEditSavingActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditSavingActivity.kt` | Form screen for creating or editing a savings goal with target/start amounts, wallet, and target date. |
| `NewEditEventActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditEventActivity.kt` | Form screen for creating or editing an event with icon, start/end dates, people, and note. |
| `NewEditPlaceActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditPlaceActivity.kt` | Form screen for creating or editing a saved place with icon, address, and map coordinates. |
| `NewEditPersonActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditPersonActivity.kt` | Form screen for creating or editing a person/contact with icon and note. |
| `NewEditCurrencyActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditCurrencyActivity.kt` | Form screen for creating or editing a currency's ISO code, name, symbol, and decimal digits. |
| `NewEditRecurrentTransactionActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditRecurrentTransactionActivity.kt` | Form screen for creating or editing a scheduled recurring transaction and its recurrence rule. |
| `NewEditRecurrentTransferActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditRecurrentTransferActivity.kt` | Form screen for creating or editing a scheduled recurring transfer and its recurrence rule. |
| `NewEditTransactionModelActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditTransactionModelActivity.kt` | Form screen for creating or editing a reusable transaction template/model. |
| `NewEditTransferModelActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditTransferModelActivity.kt` | Form screen for creating or editing a reusable transfer template/model. |
| `SplitPartsEditor.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/SplitPartsEditor.kt` | Editor helper managing multi-category split parts, remaining amount calculation, and state persistence in `NewEditTransactionActivity`. |
| `TransactionEditorRules.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/TransactionEditorRules.kt` | Rule and saved-state container governing split eligibility, hidden fields, and debt/saving constraints in `NewEditTransactionActivity`. |

### Pickers, Sorting, Tools & System Activities

| File | Path | Purpose |
| ---- | ---- | ------- |
| `CategoryPickerActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/CategoryPickerActivity.kt` | Searchable tabbed activity for selecting an income, expense, or system category. |
| `CategorySortActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/CategorySortActivity.kt` | Drag-and-drop list activity for reordering categories. |
| `CategoryRuleListActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/CategoryRuleListActivity.kt` | Displays auto-categorization pattern rules with create, edit, delete, and sort actions. |
| `CategoryRuleSortActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/CategoryRuleSortActivity.kt` | Drag-and-drop list activity for reordering category auto-matching rule priority. |
| `NewEditCategoryRuleActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/NewEditCategoryRuleActivity.kt` | Form screen for creating or editing a pattern-to-category auto-assignment rule. |
| `WalletSortActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/WalletSortActivity.kt` | Drag-and-drop list activity for reordering wallets. |
| `IconListActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/IconListActivity.kt` | Searchable grouped grid activity for picking vector icons. |
| `PlacePickerActivity.kt` | `app/src/osm/java/com/oriondev/moneywallet/ui/activity/PlacePickerActivity.kt` | `osm`-flavor map activity for selecting geographic coordinates on OpenStreetMap. |
| `CalculatorActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/CalculatorActivity.kt` | Built-in arithmetic keypad and currency-aware calculator returning computed amounts. |
| `ImportExportActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/ImportExportActivity.kt` | Screen to configure and run CSV imports and CSV/XLS/PDF exports with date, wallet, and column selection. |
| `BackupListActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/BackupListActivity.kt` | Multi-panel host for `BackupMultiPanelFragment` that tracks backup/restore progress dialogs. |
| `BackendExplorerActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/BackendExplorerActivity.kt` | Directory browser activity for selecting a folder on local disk, SAF, or WebDAV storage backends. |
| `AboutActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/AboutActivity.kt` | Single-panel activity hosting `AboutFragment` with app version, changelog, and licenses. |

### Base Activity Templates

| File | Path | Purpose |
| ---- | ---- | ------- |
| `ThemedActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/base/ThemedActivity.kt` | Base `AppCompatActivity` handling edge-to-edge system bar insets, keyboard padding, and `ThemeEngine` updates. |
| `BaseActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/base/BaseActivity.kt` | Base activity extending `ThemedActivity` that enforces app-lock checks via `LockActivity`. |
| `MultiPanelActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/base/MultiPanelActivity.kt` | Abstract base activity hosting a single `MultiPanelFragment` and delegating back navigation. |
| `SinglePanelActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/base/SinglePanelActivity.kt` | Abstract single-panel activity providing a toolbar, menu inflation, optional FAB, and content container. |
| `SinglePanelAppBarActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/base/SinglePanelAppBarActivity.kt` | Abstract `SinglePanelActivity` adding a secondary app-bar container below the toolbar. |
| `SinglePanelScrollActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/base/SinglePanelScrollActivity.kt` | Abstract `SinglePanelActivity` providing a scrollable body and expandable header area for forms. |
| `SinglePanelSimpleListActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/base/SinglePanelSimpleListActivity.kt` | Abstract `SinglePanelActivity` preconfigured with `AdvancedRecyclerView`, pull-to-refresh, and `CursorLoader`. |
| `SinglePanelViewPagerActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/activity/base/SinglePanelViewPagerActivity.kt` | Abstract `SinglePanelAppBarActivity` hosting a `TabLayout` and `ViewPager`. |

### Multi-Panel & Single-Panel Section Fragments

| File | Path | Purpose |
| ---- | ---- | ------- |
| `TransactionMultiPanelViewPagerFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/TransactionMultiPanelViewPagerFragment.kt` | Main Transactions section with Transactions/Transfers tabs, search & calendar actions, wallet-scoped FAB, and item detail panels. |
| `TransactionMultiPanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/TransactionMultiPanelFragment.kt` | Filtered transactions multi-panel fragment scoped by category, debt, budget, saving, event, place, person, or date range. |
| `CategoryMultiPanelViewPagerFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/CategoryMultiPanelViewPagerFragment.kt` | Categories section with Income/Expense/System tabs, category sort action, and `CategoryItemFragment`. |
| `OverviewSinglePanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/singlepanel/OverviewSinglePanelFragment.kt` | Overview/Reports section showing period bar charts, category pie charts, cash-flow summaries, and period settings. |
| `DebtMultiPanelViewPagerFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/DebtMultiPanelViewPagerFragment.kt` | Debts section with active/archived tabs, archive toggle, and `DebtItemFragment`. |
| `BudgetMultiPanelViewPagerFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/BudgetMultiPanelViewPagerFragment.kt` | Budgets section with active/expired tabs and `BudgetItemFragment`. |
| `SavingMultiPanelViewPagerFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/SavingMultiPanelViewPagerFragment.kt` | Savings goals section with active/completed tabs and `SavingItemFragment`. |
| `EventMultiPanelViewPagerFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/EventMultiPanelViewPagerFragment.kt` | Events section with ongoing/past tabs and `EventItemFragment`. |
| `RecurrenceMultiPanelViewPagerFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/RecurrenceMultiPanelViewPagerFragment.kt` | Recurrences section with recurring transaction/transfer tabs and detail panels. |
| `ModelMultiPanelViewPagerFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/ModelMultiPanelViewPagerFragment.kt` | Models section with transaction/transfer template tabs, quick-add actions, and detail panels. |
| `PlaceMultiPanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/PlaceMultiPanelFragment.kt` | Places section listing saved places with map launcher and `PlaceItemFragment`. |
| `PersonMultiPanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/PersonMultiPanelFragment.kt` | People section listing saved contacts with `PersonItemFragment`. |
| `WalletMultiPanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/WalletMultiPanelFragment.kt` | Wallets management multi-panel fragment with total balance header, wallet sort action, and `WalletItemFragment`. |
| `CalendarMultiPanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/CalendarMultiPanelFragment.kt` | Calendar multi-panel fragment with month/day timeline strip, daily transaction list, and `TransactionItemFragment`. |
| `SearchMultiPanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/SearchMultiPanelFragment.kt` | Search multi-panel fragment with live toolbar query input, field filter dialog, multi-select mode, and `TransactionItemFragment`. |
| `SettingMultiPanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/SettingMultiPanelFragment.kt` | Settings hub routing between `DatabaseSettingFragment`, `UserInterfaceSettingFragment`, and `UtilitySettingFragment`. |
| `BackupMultiPanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/multipanel/BackupMultiPanelFragment.kt` | Backup services multi-panel fragment listing storage backends (`Disk`, `SAF`, `WebDAV`) and hosting `BackupHandlerFragment`. |

### Primary List Fragments

| File | Path | Purpose |
| ---- | ---- | ------- |
| `TransactionListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/primary/TransactionListFragment.kt` | Primary grouped transaction list with collapsible period headers, future-dated empty-state check, and multi-selection support. |
| `TransferListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/primary/TransferListFragment.kt` | Primary grouped transfer list with future-dated empty-state check and item click navigation. |
| `CategoryListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/primary/CategoryListFragment.kt` | Primary category list filtered by category type and search query with collapsible parent categories. |
| `DebtListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/primary/DebtListFragment.kt` | Primary list of active or archived debts and credits. |
| `BudgetListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/primary/BudgetListFragment.kt` | Primary list of active or expired budgets. |
| `SavingListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/primary/SavingListFragment.kt` | Primary list of active or completed savings goals. |
| `EventListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/primary/EventListFragment.kt` | Primary list of ongoing or past events. |
| `RecurrentTransactionListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/primary/RecurrentTransactionListFragment.kt` | Primary list of scheduled recurring transactions. |
| `RecurrentTransferListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/primary/RecurrentTransferListFragment.kt` | Primary list of scheduled recurring transfers. |
| `TransactionModelListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/primary/TransactionModelListFragment.kt` | Primary list of saved transaction templates/models. |
| `TransferModelListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/primary/TransferModelListFragment.kt` | Primary list of saved transfer templates/models. |

### Settings Panels

| File | Path | Purpose |
| ---- | ---- | ------- |
| `DatabaseSettingFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/DatabaseSettingFragment.kt` | Database settings panel (`settings_database.xml`) launching Backup Services (`BackupListActivity`), Import Data, and Export Data (`ImportExportActivity`). |
| `UserInterfaceSettingFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/UserInterfaceSettingFragment.kt` | UI settings panel (`settings_user_interface.xml`) configuring income/expense colors, custom digits, date/time format, first day of week/month, grouping, primary/accent colors, and theme mode. |
| `UtilitySettingFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/UtilitySettingFragment.kt` | Utility settings panel (`settings_utility.xml`) configuring daily reminder notifications, app lock mode/key, map tile server, currencies, and category rules. |

### Secondary Detail & Handler Panels

| File | Path | Purpose |
| ---- | ---- | ------- |
| `TransactionItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/TransactionItemFragment.kt` | Detail panel displaying transaction fields, split categories, attachments, and duplicate/edit/delete actions. |
| `TransferItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/TransferItemFragment.kt` | Detail panel displaying transfer wallets, amounts, fee/tax, attachments, and edit/delete actions. |
| `WalletItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/WalletItemFragment.kt` | Detail panel displaying wallet balance, metadata, and archive/edit/delete actions. |
| `CategoryItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/CategoryItemFragment.kt` | Detail panel displaying category properties, linked transactions navigation, and edit/delete actions. |
| `BudgetItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/BudgetItemFragment.kt` | Detail panel displaying budget progress, covered categories/wallets, linked transactions, and edit/delete actions. |
| `DebtItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/DebtItemFragment.kt` | Detail panel displaying debt/credit progress, pay/receive actions, linked transactions, and archive/edit/delete actions. |
| `SavingItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/SavingItemFragment.kt` | Detail panel displaying savings goal progress, deposit/withdraw actions, linked transactions, and archive/edit/delete actions. |
| `EventItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/EventItemFragment.kt` | Detail panel displaying event date range, people, linked transactions, and edit/delete actions. |
| `PlaceItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/PlaceItemFragment.kt` | Detail panel displaying place address, map preview, linked transactions, and edit/delete actions. |
| `PersonItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/PersonItemFragment.kt` | Detail panel displaying person notes, linked transactions/debts/events, and edit/delete actions. |
| `RecurrentTransactionItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/RecurrentTransactionItemFragment.kt` | Detail panel displaying recurring transaction schedule, next occurrence, and edit/delete actions. |
| `RecurrentTransferItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/RecurrentTransferItemFragment.kt` | Detail panel displaying recurring transfer schedule, next occurrence, and edit/delete actions. |
| `TransactionModelItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/TransactionModelItemFragment.kt` | Detail panel displaying transaction template fields and edit/delete actions. |
| `TransferModelItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/TransferModelItemFragment.kt` | Detail panel displaying transfer template fields and edit/delete actions. |
| `BackupHandlerFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/secondary/BackupHandlerFragment.kt` | Secondary panel managing remote/local backup file browsing, backup creation, encrypted restore, and auto-backup settings. |

### Single-Page & Stub Fragments

| File | Path | Purpose |
| ---- | ---- | ------- |
| `AboutFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/single/AboutFragment.kt` | `MaterialAboutFragment` displaying app version, changelog trigger, store rating link, and open-source licenses. |
| `PeriodDetailSummaryFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/single/PeriodDetailSummaryFragment.kt` | Summary tab inside `PeriodDetailActivity` displaying net income bar chart and sub-period totals. |
| `PeriodDetailFlowFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/single/PeriodDetailFlowFragment.kt` | Incomes/Expenses tab inside `PeriodDetailActivity` displaying a category pie chart and category breakdown list. |
| `StubListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/stub/StubListFragment.kt` | Placeholder `RecyclerView` fragment used for layout prototyping. |
| `StubMultiPanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/stub/StubMultiPanelFragment.kt` | Placeholder `MultiPanelFragment` stub for prototyping or unfinished sections. |
| `StubMultiPanelViewPagerFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/stub/StubMultiPanelViewPagerFragment.kt` | Placeholder `MultiPanelViewPagerFragment` stub with sample tabs. |

### Base Fragment Architecture

| File | Path | Purpose |
| ---- | ---- | ------- |
| `NavigableFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/NavigableFragment.kt` | Interface allowing fragments to intercept back navigation via `navigateBack()`. |
| `MultiPanelController.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/MultiPanelController.kt` | Interface extending `NavigableFragment` to query two-pane mode (`isExtendedLayout()`) and close the secondary panel. |
| `MultiPanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/MultiPanelFragment.kt` | Core responsive master/detail fragment managing primary/secondary panels, toolbar wallet title, FAB, selection mode, and back navigation. |
| `MultiPanelAppBarFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/MultiPanelAppBarFragment.kt` | `MultiPanelFragment` subclass providing an extensible app-bar container for tabs or calendar strips. |
| `MultiPanelAppBarItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/MultiPanelAppBarItemFragment.kt` | `MultiPanelAppBarFragment` subclass wiring a single reusable `SecondaryPanelFragment` by item ID. |
| `MultiPanelCursorListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/MultiPanelCursorListFragment.kt` | `MultiPanelFragment` subclass preconfigured with `AdvancedRecyclerView`, `SwipeRefreshLayout`, and `CursorLoader`. |
| `MultiPanelCursorListItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/MultiPanelCursorListItemFragment.kt` | `MultiPanelCursorListFragment` subclass wiring list item selection to a single `SecondaryPanelFragment`. |
| `MultiPanelViewPagerFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/MultiPanelViewPagerFragment.kt` | `MultiPanelAppBarFragment` subclass hosting a `TabLayout` and `ViewPager` in the primary panel. |
| `MultiPanelViewPagerItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/MultiPanelViewPagerItemFragment.kt` | `MultiPanelViewPagerFragment` subclass pairing pager tabs with one `SecondaryPanelFragment`. |
| `MultiPanelViewPagerMultiItemFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/MultiPanelViewPagerMultiItemFragment.kt` | `MultiPanelViewPagerFragment` subclass switching between multiple typed `SecondaryPanelFragment` instances. |
| `SinglePanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/SinglePanelFragment.kt` | Abstract single-panel fragment with toolbar, wallet title loading, menu inflation, and FAB support. |
| `SecondaryPanelFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/SecondaryPanelFragment.kt` | Abstract detail-panel fragment managing item ID loading, empty state, background deletion, and toolbar actions. |
| `CursorListFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/CursorListFragment.kt` | Abstract list fragment combining `AdvancedRecyclerView`, `SwipeRefreshLayout`, `CursorLoader`, and current-wallet updates. |
| `TransactionSelectionMode.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/base/TransactionSelectionMode.kt` | Multi-select toolbar controller for transaction lists supporting bulk delete, move-to-wallet, change-category, and select-all. |

### Dialog Fragments & Pickers

| File | Path | Purpose |
| ---- | ---- | ------- |
| `AutoBackupSettingDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/AutoBackupSettingDialog.kt` | Dialog configuring automatic backup schedule, hour offset, and Wi-Fi/charging constraints. |
| `BudgetTypePickerDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/BudgetTypePickerDialog.kt` | Dialog picker for selecting budget calculation scope (expenses, incomes, or net). |
| `ChangeLogDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/ChangeLogDialog.kt` | Dialog displaying version release notes loaded from `changelog.xml`. |
| `ColorChooserDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/ColorChooserDialog.kt` | Material swatch and hex/RGB color chooser dialog with live `ThemeEngine` preview support. |
| `ColorPalette.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/ColorPalette.kt` | Internal primary and accent color swatch arrays used by `ColorChooserDialog`. |
| `CustomDigitSetupDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/CustomDigitSetupDialog.kt` | Dialog configuring currency symbol visibility, digit grouping, decimal rounding, and `+/-` sign display. |
| `DataFormatPickerDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/DataFormatPickerDialog.kt` | Dialog picker for choosing import/export file formats (CSV, XLS, PDF). |
| `EventPickerDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/EventPickerDialog.kt` | Dialog picker for selecting an event or creating a new one. |
| `ExportColumnsDialogFragment.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/ExportColumnsDialogFragment.kt` | Multi-choice dialog selecting optional columns to include in exported files. |
| `GenericProgressDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/GenericProgressDialog.kt` | Reusable indeterminate/determinate progress dialog for backup, restore, and import/export tasks. |
| `LicenseDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/LicenseDialog.kt` | Dialog listing open-source third-party libraries and their licenses. |
| `MultiCategoryPickerDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/MultiCategoryPickerDialog.kt` | Multi-select dialog for picking multiple categories (used in budgets and overview settings). |
| `OverviewSettingDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/OverviewSettingDialog.kt` | Dialog configuring overview chart grouping, date range, and category filters. |
| `ParentCategoryPickerDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/ParentCategoryPickerDialog.kt` | Single-select dialog for choosing a parent category or creating a new category. |
| `PeoplePickerDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/PeoplePickerDialog.kt` | Multi-select dialog for associating people with transactions, debts, or events. |
| `PlacePickerDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/PlacePickerDialog.kt` | Single-select dialog for choosing a saved place or creating a new one. |
| `RecurrencePickerDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/RecurrencePickerDialog.kt` | Dialog configuring RFC recurrence frequency, interval, weekdays, month rule, and end condition. |
| `WalletPickerDialog.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/fragment/dialog/WalletPickerDialog.kt` | Single- or multi-select dialog for picking wallets or launching `NewEditWalletActivity`. |

### Home Screen Widget

| File | Path | Purpose |
| ---- | ---- | ------- |
| `WalletWidgetConfigureActivity.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/widget/WalletWidgetConfigureActivity.kt` | Configuration activity shown when placing a widget to choose the target wallet and lock-screen visibility. |
| `WalletWidgetProvider.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/widget/WalletWidgetProvider.kt` | `AppWidgetProvider` rendering wallet name, live balance (masked when locked), refresh action, and quick-add transaction shortcut. |
| `WalletWidgetObserver.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/widget/WalletWidgetObserver.kt` | `ContentObserver` on `DataContentProvider.CONTENT_ALL` coalescing writes to trigger widget updates. |
| `WalletWidgetPreferences.kt` | `app/src/main/java/com/oriondev/moneywallet/ui/widget/WalletWidgetPreferences.kt` | `SharedPreferences` helper mapping each `appWidgetId` to its wallet ID and lock-visibility setting. |

## 💻 Technology Stack

Cash Ledger is built as a fully native, offline-first, and privacy-respecting Android application (`minSdk 24` / Android 7.0 through `targetSdk 35` / Android 15, `compileSdk 36`).

**Languages & Kotlin Migration**

- **Language:** Kotlin (`1.9.22`) & Java 17 — **100.0% pure Kotlin** across the entire codebase (`517 / 517` files converted across all production and test source sets, with Phases 1–7 complete and Gradle Kotlin DSL fully migrated). Follow live details in [KOTLIN_MIGRATION.mdx](KOTLIN_MIGRATION.mdx).
<div align="center">
  <img src="https://quickchart.io/chart?w=600&h=100&bkg=transparent&c=%7B%22data%22%3A%7B%22labels%22%3A%5B%22%22%5D%2C%22datasets%22%3A%5B%7B%22label%22%3A%22Kotlin%20(517)%22%2C%22data%22%3A%5B517%5D%2C%22backgroundColor%22%3A%22%237F52FF%22%7D%5D%7D%2C%22options%22%3A%7B%22maintainAspectRatio%22%3Afalse%2C%22scales%22%3A%7B%22xAxes%22%3A%5B%7B%22display%22%3Afalse%2C%22stacked%22%3Atrue%7D%5D%2C%22yAxes%22%3A%5B%7B%22display%22%3Afalse%2C%22stacked%22%3Atrue%7D%5D%7D%2C%22plugins%22%3A%7B%22datalabels%22%3A%7B%22display%22%3Afalse%7D%7D%2C%22legend%22%3A%7B%22labels%22%3A%7B%22fontSize%22%3A14%2C%22fontFamily%22%3A%22sans-serif%22%7D%2C%22position%22%3A%22bottom%22%7D%7D%2C%22type%22%3A%22horizontalBar%22%7D" alt="Language Breakdown" />
</div>

**Frontend & UI**

- **Framework:** Native Android SDK (AndroidX, XML Layouts / Views)
- **Design System:** Material Design Components & Material Symbols
- **Data Visualization & UX:** `MPAndroidChart`, `Glide`, `AppIntro`, `OSMdroid` (`osm` flavor maps), `PatternLockView`, `PinLockView`

**Backend, Storage & Quality**

- **Database:** Local SQLite & `ContentProvider` (offline-first architecture, zero accounts or telemetry)
- **Backups:** Storage Access Framework (`DocumentFile`), WebDAV via `OkHttp` (Nextcloud / NAS), AES-encrypted `Zip4j` archives, and Android Auto Backup
- **Import / Export & Recurrence:** CSV (`OpenCSV`), XLS (`JExcelApi`), PDF (`iTextPDF`), RFC recurrence (`lib-recur`), and legacy MoneyWallet / Tallybook backups
- **Static Analysis & Testing:** Detekt (`1.23.6`, zero-`!!` policy), Android Lint (`abortOnError`), JUnit 4, Robolectric, and Mockito

## 🔄 Coming from Tallybook

As Cash Ledger is a separate app with its own application id, it installs beside the original Tallybook or MoneyWallet and does not replace them or carry its data across on its own. Please refer to [MIGRATION.md](MIGRATION.md) for information on migrating your data.

## 📚 Docs

- [Kotlin Migration Roadmap & Tracker](KOTLIN_MIGRATION.mdx)
- [Kotlin Migration Guidelines](docs/KOTLIN_GUIDELINES.md)
- [FAQ](docs/FAQ.md)
- [Moving from Tallybook](MIGRATION.md)
- [CSV import format](docs/CSV.md)
- [Privacy](PRIVACY.md)
- [Third party notices](THIRD_PARTY_NOTICES.md)

Every release note is on the [releases page](https://github.com/solomonrajan/cashledger/releases).

## 🛠️ Build from source

Build the `floss` + `osm` flavors, which use OpenStreetMap and no proprietary services:

```bash
./gradlew assembleFlossOsmDebug
```

Run unit tests, Android Lint, and Detekt static analysis locally (matching CI):

```bash
./gradlew testFlossOsmDebugUnitTest lintFlossOsmDebug detekt
```

Requirements: a recent Android SDK (`compileSdk 36`) and JDK 17 or newer. Release builds use JDK 21, which is what the GitHub Actions build server uses, so a release built on an older JDK will not reproduce.

## 🤝 Contributing

Bug reports and pull requests are welcome in the [issue tracker](https://github.com/solomonrajan/cashledger/issues). Current direction and open work live in the pinned [roadmap issue](https://github.com/solomonrajan/cashledger/issues/15).

[CONTRIBUTING.md](CONTRIBUTING.md) has the bar a pull request is held to, including an AI written one, and the steps for translating.

## 🙏 Credits and Acknowledgment

Cash Ledger is free software under the GNU General Public License v3.0 or later, the same license as the project it came from. See [LICENSE.md](LICENSE.md).

### The History of Cash Ledger

The original code that laid the foundation for this project was **MoneyWallet** ([repository](https://github.com/AndreAle94/moneywallet)), created by [AndreAle94](https://github.com/AndreAle94) and contributors. MoneyWallet was an excellent open-source expense tracker but has not seen a release since 2021.

To keep the project alive, [herrerad85](https://github.com/herrerad85) created **Tallybook** ([repository](https://github.com/herrerad85/tallybook)), a maintained fork of MoneyWallet. Tallybook carried the torch forward, ensuring the app continued to work.

**Cash Ledger** is a fork of Tallybook. I forked this project to continue its legacy, deeply modernizing the UI/UX, refining the design aesthetics, and ensuring the app remains usable and up-to-date with modern Android standards. The goal is to provide a premium, dynamic, and beautiful interface while keeping the powerful offline-first core functionality that users loved in the original apps.

We owe a huge thanks to [AndreAle94](https://github.com/AndreAle94) and [herrerad85](https://github.com/herrerad85) for their hard work. Cash Ledger is independent and is not endorsed by or affiliated with the original authors.

<div align="justify">

The intro illustrations and the new app icon are designed by [solomonrajan](https://github.com/solomonrajan) (commit ID [3b9cac8](https://github.com/solomonrajan/cashledger/commit/3b9cac8)), released under the GPLv3. The category picker icons and UI elements use glyphs from Material Symbols. Full license texts are in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

</div>
