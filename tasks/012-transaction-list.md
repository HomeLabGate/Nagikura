# Task 012: Transaction list, search and filters

**Milestone:** M2 Accounts and transactions  
**Depends on:** [011](011-transactions.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Browse transactions.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- List grouped by day, dates in the chosen calendar.
- Search by note, category and account name (Persian and English).
- Filters: date range, account, category, type, currency.

## Acceptance criteria

- [ ] Filters combine correctly; empty results show a calm empty state.
- [ ] Search finds Persian and English text.

## Tests

- DAO/query tests for each filter and combinations; search tests with Persian text.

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
