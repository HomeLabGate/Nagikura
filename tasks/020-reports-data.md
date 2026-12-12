# Task 020: Report data by month, category and account

**Milestone:** M6 Reports and charts  
**Depends on:** [012](012-transaction-list.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Compute report data per currency.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Aggregations: income and expense per month, per category, per account, for a chosen currency and period, in the chosen calendar.

## Acceptance criteria

- [ ] Numbers match the transaction list for the same filters.

## Tests

- Unit tests for each aggregation, month boundaries in both calendars, multiple currencies.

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
