# Task 019: Splitting costs with friends

**Milestone:** M5 Debts, loans and splitting  
**Depends on:** [018](018-debts.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Split shared expenses and see who owes whom.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Local contacts only (entered by hand, or picked with the system contact picker; no contacts permission unless the owner agrees).
- Split equally or by amounts; balances per person per currency; settle up.

## Acceptance criteria

- [ ] Balances are correct for equal and custom splits; settling clears them.

## Tests

- Unit tests for split rounding (no lost minor units) and balances.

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
