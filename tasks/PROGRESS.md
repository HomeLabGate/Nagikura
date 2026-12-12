# Progress

**Milestone mode (Kimi in fcc-claude only, AGENTS.md section 9a).** On its milestone branch, the agent
works on the **first `- [ ]` line**, finishes it, then immediately continues with the next one without
waiting for the owner. Each milestone gets one draft pull request, which only the owner merges. It stops
only at the end of a milestone, when blocked, when a push fails, or when the next task needs something
from the owner. Other agents use branches and pull requests and tick the box in their PR.

Mark done as `- [x] NNN title — YYYY-MM-DD — <level>`, where level is **unit tests**, **build only**,
**verified on device** (only the owner can mark this) or **not tested**.

Owner-gated tasks (the owner must do or check something, for example a real-device SMS check on the A54,
a permission prompt, or confirming a proposed decision) are marked `- [~] NNN title (waiting for owner:
<what>)` after the agent has done its part (AGENTS.md section 9b). The agent skips them and goes on unless a
later task depends on them. Owner phone checks listed under "Owner check" in a task file never block.

The GitHub issue number equals the task number for tasks 001 to 029. Kimi lists `Closes #NNN` for each
finished task in the milestone's draft pull request body, not in commit messages.

## M1 Foundation

- [x] 001 [Gradle skeleton and app shell](001-gradle-skeleton.md) — 2026-12-12 — unit tests
- [~] 002 [CI: make the build checks mandatory](002-ci.md) (waiting for owner: CI green after GitHub billing is fixed)
- [x] 003 [Encrypted database (Room + SQLCipher)](003-encrypted-database.md)
  — 2026-12-13 — unit tests. Database instrumentation passed on the A54 (API 37).
- [x] 004 [Persian and English, RTL support](004-i18n-rtl.md) — 2026-12-13 — unit tests
  A54 live language switching, digits and layout direction passed in both languages.
- [x] 005 [Jalali and Gregorian date utilities](005-date-utilities.md) — 2026-12-13 — unit tests
- [x] 006 [Theme tokens: Kakehashi base and Liquid Glass palettes](006-theme-tokens.md) — 2026-12-13 — unit tests
- [x] 007 [Theme engine and settings picker](007-theme-engine-picker.md) — 2026-12-13 — unit tests
- [x] 008 [Glass surface components](008-glass-surfaces.md) — 2026-12-13 — unit tests
- [x] 030 [Branded intro screen with the calligraphy](030-branded-intro.md) — 2026-12-13 — unit tests

## M2 Accounts and transactions

- [x] 009 [Accounts: cash, bank card, wallet, any currency](009-accounts.md) — 2026-12-13 — unit tests
- [x] 010 [Categories with default sets in both languages](010-categories.md) — 2026-12-13 — unit tests
- [x] 011 [Income, expense and transfer](011-transactions.md) — 2026-12-13 — unit tests
- [x] 012 [Transaction list, search and filters](012-transaction-list.md) — 2026-12-13 — unit tests

## M3 Budgets

- [x] 013 [Monthly budgets per category and currency](013-budgets.md) — 2026-12-13 — unit tests
- [x] 014 [Budget progress and warnings](014-budget-progress.md) — 2026-12-13 — unit tests

## M4 Recurring bills and savings goals

- [x] 015 [Recurring bills and subscriptions](015-recurring.md) — 2026-12-13 — unit tests
- [x] 016 [Reminders for bills](016-reminders.md) — 2026-12-13 — unit tests
- [x] 017 [Savings goals](017-savings-goals.md) — 2026-12-13 — unit tests

## M5 Debts, loans and splitting

- [x] 018 [Debts, loans and installments](018-debts.md) — 2026-12-13 — unit tests
- [x] 019 [Splitting costs with friends](019-splitting.md) — 2026-12-13 — unit tests

## M6 Reports and charts

- [x] 020 [Report data by month, category and account](020-reports-data.md) — 2026-12-13 — unit tests
- [x] 021 [Report charts](021-charts.md) — 2026-12-13 — unit tests

## M7 Bank SMS

- [x] 022 [Bank SMS parser framework](022-sms-parser-framework.md) — 2026-12-13 — unit tests
- [x] 023 [Iranian bank formats from synthetic samples](023-iranian-bank-formats.md) — 2026-12-13 — unit tests
- [x] 024 [SMS review queue](024-sms-review-queue.md) — 2026-12-13 — unit tests
- [x] 025 [Read new bank SMS automatically](025-receive-sms.md) — 2026-12-13 — unit tests
- [x] 026 [One-time import of old bank SMS](026-sms-import.md) — 2026-12-13 — unit tests

## M8 Backup and privacy

- [x] 027 [Encrypted backup and restore](027-backup-restore.md) — 2026-12-13 — unit tests
- [x] 028 [CSV export](028-csv-export.md) — 2026-12-13 — unit tests
- [x] 029 [App lock with biometric or PIN](029-app-lock.md) — 2026-12-13 — unit tests

## Blocked

None.
