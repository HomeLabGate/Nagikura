<p align="center"><img src="docs/brand/header.jpg" width="720" alt="Nagikura 凪蔵 brush calligraphy"></p>

<h1 align="center">Nagikura 凪蔵</h1>
<p align="center"><strong>A quiet, offline ledger for Android.</strong><br>
Know what came in, what went out, and what you still owe.</p>
<p align="center">
  <a href="https://github.com/PouryaFA81/Nagikura/releases/latest"><strong>Download the signed APK</strong></a>
  · <a href="#getting-started">Getting started</a>
  · <a href="#privacy">Privacy</a>
</p>

<p align="center"><img src="docs/brand/ledger-overview.svg" width="720"
  alt="Illustrated overview of Nagikura’s ledger, cash-flow chart, and optional bank SMS alerts"></p>

## Your money at a glance

| For everyday use | What Nagikura does |
| --- | --- |
| **Record** | Track cash, cards and wallets. Search income, expenses and transfers. Pick currencies including IRT, IRR, USD and AZN, or add your own code. |
| **Plan** | Set budgets and savings goals, schedule bill reminders, record money borrowed or lent, and split expenses. |
| **Review** | See money in, money out and the difference. Tap a month for details. Reports keep currencies separate; they do not apply tax rates or convert balances. |
| **Make it yours** | English or Persian, right-to-left layout, Jalali or Gregorian dates, warm light or true-black OLED themes. |

## Getting started

1. Download the signed APK under **Assets** on [GitHub Releases](https://github.com/PouryaFA81/Nagikura/releases/latest). Nagikura runs on **Android 13 and newer**.
2. Open it and follow the short tour, or skip straight to **More → Accounts** and create a wallet. It is always available again under **More → About → Replay app tour**.
3. From **Activity**, add an income or expense. **Reports** shows the result in that currency.

Already using an official release? Install the new signed APK **over** it; do not uninstall to
update. If you use ADB: download the APK, run the following in its folder, replacing the filename on
later releases, and make sure ADB prints `Success`. The checksum check uses the companion file
from the same GitHub release and is optional.

```sh
sha256sum -c Nagikura-v0.3.0.apk.sha256
adb devices
adb install -r Nagikura-v0.3.0.apk
```

For future updates, **More → About → Check for updates on GitHub** opens the latest release in
your browser. Nagikura does not check in the background or install updates itself.

## Optional: bank SMS

In **More → Bank SMS**, turn on **Watch new bank SMS**. Android asks for SMS permission.
Enable **Bank SMS alerts** if you also want a notification. If you deny notifications, recognized
messages can still make drafts in the app. Importing old messages asks for separate inbox access.

- **Review** opens the draft to check the amount, wallet and category.
- **Quick add** saves from the notification, without opening Nagikura. It requires a recognized
  sender, no suspected duplicate, exactly one active wallet in the draft currency (IRR for the
  current formats), and app lock off. Quick-added entries are uncategorized and can be edited.
- SMS from supported Iranian banks are parsed on-device; not every sender or message format is
  supported. Android limits whether an installer can allow SMS access. If it cannot, the manual
  ledger still works. Nagikura doesn't send texts or make payments.

## Privacy

The ledger lives in a local SQLCipher database. There is no account, internet permission,
analytics or ads. The app does not store full SMS bodies. Drafts may retain parsed details such as
a sender, a masked account hint and amounts. Banking notifications are hidden on the lock screen;
if there is a Quick add action, the amount and direction appear in the unlocked notification shade.
Nothing becomes a ledger entry until you confirm it.

Set an app lock in **More → Privacy**. You can make a password-encrypted backup or export CSV.
**CSV is not encrypted.** Keep it private unless you intend to share it.

## Build and contribute

Use the included Gradle wrapper and Android SDK Platform 37. The app compiles to Java 17 bytecode;
use a JDK supported by the project's Android Gradle Plugin.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
./scripts/check-private.sh
```

The debug APK lands in `app/build/outputs/apk/debug/`. On a test device you can also run
`./gradlew :app:connectedDebugAndroidTest`. See the [roadmap](docs/ROADMAP.md),
[design guide](docs/design/design-system.md), and [contributor instructions](AGENTS.md).
Use only fictional data in tests, screenshots and issues.

## License

Source code: [GNU GPL v3 or later](LICENSE) (SPDX: `GPL-3.0-or-later`).
Dependencies and fonts have separate [notices](THIRD_PARTY_NOTICES.md).
The name, icon and calligraphy are reserved branding; see the [brand guide](docs/brand/brand.md).
