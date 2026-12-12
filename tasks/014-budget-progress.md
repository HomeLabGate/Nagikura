# Task 014: Budget progress and warnings

**Milestone:** M3 Budgets  
**Depends on:** [013](013-budgets.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Show how much of each budget is used and warn before it runs out.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Progress bars with amounts and percentages; warning near the limit (for example 80%) and when over.
- Warnings use text and icons, not color alone; optional local notification.

## Acceptance criteria

- [ ] Progress matches spending; warnings appear at the thresholds.
- [ ] Status is understandable without color.

## Tests

- Unit tests for thresholds and progress values.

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
