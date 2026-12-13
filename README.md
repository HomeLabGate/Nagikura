<p align="center"><img src="docs/brand/header.jpg" alt="Nagikura 凪蔵, brush calligraphy" width="720"></p>

# Nagikura 凪蔵

**A quiet, offline ledger for Android.** Track your money without creating an
account or linking it to a server. The name joins *nagi* (calm water) and *kura*
(storehouse).

## What you can do

- **Keep a daily ledger.** Track cash, bank cards, and wallets. Record income,
  expenses, and transfers, then search or filter your history. Balances and
  reports stay separate by currency.
- **Plan ahead.** Set monthly budgets and savings goals, schedule local bill
  reminders, and track debts, installments, and shared expenses.
- **See where the money went.** Explore monthly cash flow and spending by category
  or account. Select a month in the chart to see its exact totals.
- **Make it yours.** Choose English or Persian (with right-to-left layout), Jalali
  or Gregorian dates, and warm light or true-black OLED themes. Accounts,
  categories, and settings expand in place on the More tab.

## What stays on your device

Nagikura stores its ledger in a local SQLCipher database. The app has no internet
permission, account requirement, analytics, or ads. You can enable an app lock,
create a password-encrypted backup, or export CSV. CSV files are not encrypted;
share them only if you intend to disclose their contents.

Optional bank SMS import supports selected Iranian bank formats. It reads messages
on-device only with Android permission and puts recognized entries in a review
queue. You can use the entire manual ledger without granting SMS access.

## Build from source

Nagikura runs on **Android 13 (API 33) and newer**. To build it, use the included
Gradle wrapper with JDK 17 and Android SDK Platform 37 (Build Tools 37).

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest :app:lintDebug
./scripts/check-private.sh
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. On a connected
test device, run `./gradlew :app:connectedDebugAndroidTest` for the instrumented
checks. This is an early release; bank SMS parsing is not supported for every bank.

## Contributing

Start with the [roadmap](docs/ROADMAP.md), [design guide](docs/design/design-system.md),
and [contributor instructions](AGENTS.md). Use only fictional accounts, amounts,
phone numbers, and messages in issues, patches, and screenshots.

## License

Nagikura's source code is licensed under **GNU GPL version 3 or, at your option,
any later version** ([LICENSE](LICENSE), SPDX: `GPL-3.0-or-later`).
Copyright (C) 2026 Pourya FA.

Dependencies and bundled fonts have their own [license notices](THIRD_PARTY_NOTICES.md).
The project name, logo, app icon, and calligraphy are reserved branding, not licensed
as code. See the [branding guide](docs/brand/brand.md) before publishing a fork.
