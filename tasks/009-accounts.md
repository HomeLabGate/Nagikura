# Task 009: Accounts: cash, bank card, wallet, any currency

**Milestone:** M2 Accounts and transactions  
**Depends on:** [003](003-encrypted-database.md), [005](005-date-utilities.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Create, edit and archive accounts.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Account: name, type (cash, bank card, wallet), ISO 4217 currency, opening balance, archived flag.
- Account list grouped or totalled per currency; no conversion.
- Add/edit/archive screens in English and Persian.

## Acceptance criteria

- [ ] Accounts of all three types can be added in any currency.
- [ ] Totals are shown per currency.
- [ ] Archived accounts keep their history.

## Tests

- DAO tests for create, edit, archive.
- Unit test that totals never mix currencies.

## Verify

```bash
./gradlew :app:assembleDebug :app:lintDebug testDebugUnitTest
scripts/check-private.sh
```

## Do not touch

- Other tasks' scope; do not start the next task
- Decisions in `docs/DECISIONS.md` (propose changes in the PR)
- `LICENSE`
- Nagisumi and Kakehashi checkouts (read-only references)
