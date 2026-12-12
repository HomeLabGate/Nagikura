# Task 013: Monthly budgets per category and currency

**Milestone:** M3 Budgets  
**Depends on:** [011](011-transactions.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Set monthly spending limits per category, per currency.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Budget: category, currency, monthly limit, start month.
- Budgets screen listing budgets per currency, add/edit/delete.

## Acceptance criteria

- [ ] One budget per category and currency per month.
- [ ] Spending counts only expenses in that category and currency.

## Tests

- DAO tests; unit tests for monthly spent calculation across month boundaries in both calendars.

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
