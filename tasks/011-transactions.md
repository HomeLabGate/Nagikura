# Task 011: Income, expense and transfer

**Milestone:** M2 Accounts and transactions  
**Depends on:** [010](010-categories.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Record income, expense and transfers between accounts.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Transaction: type, amount (minor units), account, category (income/expense), destination account (transfer), date, note.
- Transfer only between accounts of the same currency; show a clear error otherwise.
- Add/edit/delete with confirmation.

## Acceptance criteria

- [ ] Each type saves correctly and updates account balances.
- [ ] Cross-currency transfers are refused with an explanation.

## Tests

- Unit tests for balance calculation and the same-currency transfer rule; DAO tests.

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
