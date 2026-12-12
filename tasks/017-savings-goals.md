# Task 017: Savings goals

**Milestone:** M4 Recurring bills and savings goals  
**Depends on:** [009](009-accounts.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Track progress toward savings goals.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Goal: name, target amount, currency, optional linked account, target date.
- Add money to a goal; progress display.

## Acceptance criteria

- [ ] Progress is per currency; reaching the target is shown clearly.

## Tests

- DAO tests; unit tests for progress.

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
