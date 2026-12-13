# Roadmap

Status: **M1–M8 implemented** (002 still waiting on CI billing). Eight milestones,
M1 to M8, also created as GitHub milestones
with one issue per task. Each task has a file in [tasks/](../tasks/README.md). Tick a box in the
same PR that finishes the task. Milestones are done in order unless the owner says otherwise.

## M1 Foundation

Project skeleton, CI (build, unit tests, lint, privacy check), encrypted database, Persian/English + RTL, Jalali/Gregorian dates, design system (Kakehashi base, Liquid Glass themes, glass surfaces).

- [x] [001 Gradle skeleton and app shell](../tasks/001-gradle-skeleton.md)
- [ ] [002 CI: build, unit tests, lint, privacy guard, secret scan](../tasks/002-ci.md)
- [x] [003 Encrypted database (Room + SQLCipher)](../tasks/003-encrypted-database.md)
- [x] [004 Persian and English, RTL support](../tasks/004-i18n-rtl.md)
- [x] [005 Jalali and Gregorian date utilities](../tasks/005-date-utilities.md)
- [x] [006 Theme tokens: Kakehashi base and Liquid Glass palettes](../tasks/006-theme-tokens.md)
- [x] [007 Theme engine and settings picker](../tasks/007-theme-engine-picker.md)
- [x] [008 Glass surface components](../tasks/008-glass-surfaces.md)
- [x] [030 Branded intro screen with the calligraphy](../tasks/030-branded-intro.md)

## M2 Accounts and transactions

Accounts (cash, bank card, wallet) with a searchable currency picker, including IRT, IRR,
USD, AZN and custom codes, categories with default sets in both languages, income/expense/transfer, list, search and filters.

- [x] [009 Accounts: cash, bank card, wallet, any currency](../tasks/009-accounts.md)
- [x] [010 Categories with default sets in both languages](../tasks/010-categories.md)
- [x] [011 Income, expense and transfer](../tasks/011-transactions.md)
- [x] [012 Transaction list, search and filters](../tasks/012-transaction-list.md)

## M3 Budgets

Monthly per-category limits per currency, progress and warnings.

- [x] [013 Monthly budgets per category and currency](../tasks/013-budgets.md)
- [x] [014 Budget progress and warnings](../tasks/014-budget-progress.md)

## M4 Recurring bills and savings goals

Recurring bills and subscriptions with reminders, and savings goals.

- [x] [015 Recurring bills and subscriptions](../tasks/015-recurring.md)
- [x] [016 Reminders for bills](../tasks/016-reminders.md)
- [x] [017 Savings goals](../tasks/017-savings-goals.md)

## M5 Debts, loans and splitting

Record **I borrowed** or **I lent**, mark partial repayments, and review what is still owed
separately by currency. Installments are optional, and split contacts stay local.

- [x] [018 Debts, loans and installments](../tasks/018-debts.md)
- [x] [019 Splitting costs with friends](../tasks/019-splitting.md)

## M6 Reports and charts

Reports show period cash flow, a selectable month comparison, and category and account
breakdowns in one currency at a time. Transfers and tracked loans do not count as
income or expenses. Reports show open loan balances separately from the chosen
period and do not calculate tax.

- [x] [020 Report data by month, category and account](../tasks/020-reports-data.md)
- [x] [021 Report charts](../tasks/021-charts.md)

## M7 Bank SMS

Bank SMS: parser framework, Iranian bank formats from synthetic samples only, review queue, automatic reading of new SMS, one-time import.

- [x] [022 Bank SMS parser framework](../tasks/022-sms-parser-framework.md)
- [x] [023 Iranian bank formats from synthetic samples](../tasks/023-iranian-bank-formats.md)
- [x] [024 SMS review queue](../tasks/024-sms-review-queue.md)
- [x] [025 Read new bank SMS automatically](../tasks/025-receive-sms.md)
- [x] [026 One-time import of old bank SMS](../tasks/026-sms-import.md)

## M8 Backup and privacy

Encrypted backup and restore, CSV export, app lock (biometric/PIN).

- [x] [027 Encrypted backup and restore](../tasks/027-backup-restore.md)
- [x] [028 CSV export](../tasks/028-csv-export.md)
- [x] [029 App lock with biometric or PIN](../tasks/029-app-lock.md)


## v0.3.0 · Getting started and bank SMS alerts

- Guided tour, replayable in More → About.
- Optional new-message drafts and separate bank notification permission.
- Notification actions for review or confirmed quick add to an unambiguous wallet.
- GitHub release shortcut and public install guide.
