# Task 021: Report charts

**Milestone:** M6 Reports and charts  
**Depends on:** [020](020-reports-data.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Show reports as calm charts.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Bar chart per month, category breakdown, account breakdown; currency selector.
- Charts drawn with Compose; labels and values readable, RTL-aware; no chart library unless needed and GPL-compatible.

## Acceptance criteria

- [ ] Charts match the report data; empty periods show an empty state; works in Persian RTL.

## Tests

- Unit tests for chart scaling; Compose UI test that charts render.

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
