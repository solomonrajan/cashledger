<div align="center">

<img src="pictures/icon.png" width="160" alt="Cash Ledger Icon">

# Cash Ledger

**An offline-first, privacy-respecting personal finance and budget tracker for Android.**

[![License: GPLv3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE.md)
[![GitHub release](https://img.shields.io/github/v/release/solomonrajan/cashledger)](https://github.com/solomonrajan/cashledger/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF?logo=kotlin&logoColor=white)](KOTLIN_MIGRATION.mdx)
[![Android API](https://img.shields.io/badge/Android-API_24%2B-3DDC84?logo=android&logoColor=white)](app/build.gradle.kts)

[<img src="https://raw.githubusercontent.com/rubenpgrady/get-it-on-github/refs/heads/main/get-it-on-github.png" alt="Get it on GitHub" height="64">](https://github.com/solomonrajan/cashledger/releases/latest)

</div>

Cash Ledger tracks your income, expenses, transfers, budgets, debts, and savings goals completely offline — no accounts, no ads, and no telemetry. Release APKs built via GitHub Actions are reproducible and signed by the developer. See [PRIVACY.md](PRIVACY.md) for full details.

<div align="center">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/02_transactions.png" width="23%" alt="Transactions">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/03_overview.png" width="23%" alt="Overview">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/04_budgets.png" width="23%" alt="Budgets">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/05_add_transaction.png" width="23%" alt="Add Transaction">
</div>

---

## Highlights

| Area | Capabilities |
| :--- | :--- |
| **Wallets & Currencies** | Multiple wallets with independent currencies, inter-wallet transfers, and home screen balance widgets |
| **Transactions & Planning** | Hierarchical categories, split transactions, auto-categorization rules, recurring schedules, and reusable templates |
| **Budgets & Goals** | Period budgets across multiple categories/wallets, savings goals, debts/credits, events, people, and OpenStreetMap places |
| **Reports & Calendar** | Period cash-flow summaries, category breakdown charts, and a calendar strip highlighting active days |
| **Material Design 3 UI** | Jetpack Compose screens with **Tonal Spot High Contrast** (WCAG AAA), Android 12+ Material You Dynamic Color, curated palettes, and Light/Dark/System modes |
| **Backups & Security** | AES-encrypted backups to local storage, SAF, or WebDAV (Nextcloud/NAS); CSV import; CSV/XLS/PDF export; PIN, pattern, or biometric lock |

---

## Tech Stack

- **Language:** 100% Kotlin (`1.9.22`) targeting Java 17 (`minSdk 24` – `targetSdk 35`, `compileSdk 36`)
- **UI & Theming:** Jetpack Compose, Material Design 3 (`SchemeTonalSpot`, `contrastLevel = 1.0`), DataStore Preferences, adaptive compact/two-pane layouts
- **Storage & Sync:** Local SQLite (`ContentProvider`), `DocumentFile` (SAF), `OkHttp` (WebDAV), `Zip4j`
- **Charts, Maps & Docs:** `MPAndroidChart`, `OSMdroid` (`osm` flavor), `OpenCSV`, `JExcelApi`, `iTextPDF`
- **Quality & Testing:** Detekt (`1.23.6`, zero-`!!` policy), Android Lint, JUnit 4, Robolectric, Mockito

---

## Build & Verify

Build the `floss` + `osm` debug APK (no proprietary services):

```bash
./gradlew assembleFlossOsmDebug
```

Run unit tests, Android Lint, and Detekt static analysis:

```bash
./gradlew testFlossOsmDebugUnitTest lintFlossOsmDebug detekt
```

> **Requirements:** Android SDK (`compileSdk 36`) and JDK 17+ (CI uses JDK 21 for reproducible release builds).

---

## Documentation & Migration

- **Migrating from Tallybook / MoneyWallet:** Cash Ledger uses its own application ID and installs alongside older forks — see [MIGRATION.md](MIGRATION.md).
- **Guides & Policies:** [FAQ](docs/FAQ.md) · [CSV Import Format](docs/CSV.md) · [Privacy Policy](PRIVACY.md) · [Kotlin Guidelines](docs/KOTLIN_GUIDELINES.md) · [Kotlin Migration](KOTLIN_MIGRATION.mdx) · [Third-Party Notices](THIRD_PARTY_NOTICES.md)

---

## Contributing

Bug reports, feature ideas, and pull requests are welcome! Check the [issue tracker](https://github.com/solomonrajan/cashledger/issues), the pinned [roadmap](https://github.com/solomonrajan/cashledger/issues/15), and [CONTRIBUTING.md](CONTRIBUTING.md) (including translation steps and PR standards) before getting started.

---

## Credits and Acknowledgment

Cash Ledger is free software released under the **GNU General Public License v3.0 or later** ([LICENSE.md](LICENSE.md)).

- **Upstream Foundation:** Built upon [MoneyWallet](https://github.com/AndreAle94/moneywallet) by [AndreAle94](https://github.com/AndreAle94) and contributors, and continued through [Tallybook](https://github.com/herrerad85/tallybook) by [herrerad85](https://github.com/herrerad85). Huge thanks to both authors for their open-source work. Cash Ledger is an independent fork and is not endorsed by or affiliated with the original authors.
- **Design & Assets:** App icon and intro illustrations by [solomonrajan](https://github.com/solomonrajan) ([3b9cac8](https://github.com/solomonrajan/cashledger/commit/3b9cac8)), released under GPLv3; UI glyphs from Material Symbols.
- **Open-Source Libraries:** Full third-party license attributions are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
