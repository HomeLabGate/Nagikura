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
- [ ] 006 [Theme tokens: Kakehashi base and Liquid Glass palettes](006-theme-tokens.md)
- [ ] 007 [Theme engine and settings picker](007-theme-engine-picker.md)
- [ ] 008 [Glass surface components](008-glass-surfaces.md)
- [ ] 030 [Branded intro screen with the calligraphy](030-branded-intro.md)

## M2 Accounts and transactions

- [ ] 009 [Accounts: cash, bank card, wallet, any currency](009-accounts.md)
- [ ] 010 [Categories with default sets in both languages](010-categories.md)
- [ ] 011 [Income, expense and transfer](011-transactions.md)
- [ ] 012 [Transaction list, search and filters](012-transaction-list.md)

## M3 Budgets

- [ ] 013 [Monthly budgets per category and currency](013-budgets.md)
- [ ] 014 [Budget progress and warnings](014-budget-progress.md)

## M4 Recurring bills and savings goals

- [ ] 015 [Recurring bills and subscriptions](015-recurring.md)
- [ ] 016 [Reminders for bills](016-reminders.md)
- [ ] 017 [Savings goals](017-savings-goals.md)

## M5 Debts, loans and splitting

- [ ] 018 [Debts, loans and installments](018-debts.md)
- [ ] 019 [Splitting costs with friends](019-splitting.md)

## M6 Reports and charts

- [ ] 020 [Report data by month, category and account](020-reports-data.md)
- [ ] 021 [Report charts](021-charts.md)

## M7 Bank SMS

- [ ] 022 [Bank SMS parser framework](022-sms-parser-framework.md)
- [ ] 023 [Iranian bank formats from synthetic samples](023-iranian-bank-formats.md)
- [ ] 024 [SMS review queue](024-sms-review-queue.md)
- [ ] 025 [Read new bank SMS automatically](025-receive-sms.md)
- [ ] 026 [One-time import of old bank SMS](026-sms-import.md)

## M8 Backup and privacy

- [ ] 027 [Encrypted backup and restore](027-backup-restore.md)
- [ ] 028 [CSV export](028-csv-export.md)
- [ ] 029 [App lock with biometric or PIN](029-app-lock.md)

## Blocked

None.
