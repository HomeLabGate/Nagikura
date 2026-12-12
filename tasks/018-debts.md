# Task 018: Debts, loans and installments

**Milestone:** M5 Debts, loans and splitting  
**Depends on:** [011](011-transactions.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Track money owed and lent, including installment plans.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Debt/loan: person, direction (I owe / owes me), amount, currency, dates.
- Installment plan: count, amount, schedule; mark installments paid.
- Payments update the remaining amount.

## Acceptance criteria

- [ ] Remaining amounts are correct after payments; schedules handle month ends.

## Tests

- Unit tests for remaining balance and installment schedule.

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
