# Tasks

One file per task, in the order below. Each task is one pull request, near the ~600 changed-line
budget, and has a matching GitHub issue in its milestone.

**Kimi in fcc-claude** works on one branch per milestone, opens one draft pull request per milestone
(merged by the owner) and ticks [PROGRESS.md](PROGRESS.md): see AGENTS.md section 9a and
[docs/KICKOFF_PROMPT.md](../docs/KICKOFF_PROMPT.md). **Every other agent** uses a branch and a pull
request:

How to work on a task: read `AGENTS.md`, this task file and its issue, branch
`agent/<agent>/<topic>` from the latest `origin/main`, do the scope, run the verify commands, open
one PR, then stop and wait for review and merge.

Each task file has: goal, files to read first, scope, acceptance criteria, tests, verify commands,
and a "do not touch" list.

## M1 Foundation

- [ ] [001 Gradle skeleton and app shell](001-gradle-skeleton.md)
- [ ] [002 CI: build, unit tests, lint, privacy guard, secret scan](002-ci.md)
- [ ] [003 Encrypted database (Room + SQLCipher)](003-encrypted-database.md)
- [ ] [004 Persian and English, RTL support](004-i18n-rtl.md)
- [ ] [005 Jalali and Gregorian date utilities](005-date-utilities.md)
- [ ] [006 Theme tokens: Kakehashi base and Liquid Glass palettes](006-theme-tokens.md)
- [ ] [007 Theme engine and settings picker](007-theme-engine-picker.md)
- [ ] [008 Glass surface components](008-glass-surfaces.md)
- [ ] [030 Branded intro screen with the calligraphy](030-branded-intro.md)

## M2 Accounts and transactions

- [ ] [009 Accounts: cash, bank card, wallet, any currency](009-accounts.md)
- [ ] [010 Categories with default sets in both languages](010-categories.md)
- [ ] [011 Income, expense and transfer](011-transactions.md)
- [ ] [012 Transaction list, search and filters](012-transaction-list.md)

## M3 Budgets

- [ ] [013 Monthly budgets per category and currency](013-budgets.md)
- [ ] [014 Budget progress and warnings](014-budget-progress.md)

## M4 Recurring bills and savings goals

- [ ] [015 Recurring bills and subscriptions](015-recurring.md)
- [ ] [016 Reminders for bills](016-reminders.md)
- [ ] [017 Savings goals](017-savings-goals.md)

## M5 Debts, loans and splitting

- [ ] [018 Debts, loans and installments](018-debts.md)
- [ ] [019 Splitting costs with friends](019-splitting.md)

## M6 Reports and charts

- [ ] [020 Report data by month, category and account](020-reports-data.md)
- [ ] [021 Report charts](021-charts.md)

## M7 Bank SMS

- [ ] [022 Bank SMS parser framework](022-sms-parser-framework.md)
- [ ] [023 Iranian bank formats from synthetic samples](023-iranian-bank-formats.md)
- [ ] [024 SMS review queue](024-sms-review-queue.md)
- [ ] [025 Read new bank SMS automatically](025-receive-sms.md)
- [ ] [026 One-time import of old bank SMS](026-sms-import.md)

## M8 Backup and privacy

- [ ] [027 Encrypted backup and restore](027-backup-restore.md)
- [ ] [028 CSV export](028-csv-export.md)
- [ ] [029 App lock with biometric or PIN](029-app-lock.md)

