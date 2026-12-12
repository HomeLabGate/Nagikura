# Task 015: Recurring bills and subscriptions

**Milestone:** M4 Recurring bills and savings goals  
**Depends on:** [011](011-transactions.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Define repeating payments and incomes.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Recurring rule: name, amount, currency, account, category, frequency (weekly, monthly, yearly), next due date, end.
- List of upcoming items; mark as paid creates the transaction.

## Acceptance criteria

- [ ] Next due dates advance correctly, including month ends and Jalali months.

## Tests

- Unit tests for schedule calculation in both calendars.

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
