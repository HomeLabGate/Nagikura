# Task 028: CSV export

**Milestone:** M8 Backup and privacy  
**Depends on:** [012](012-transaction-list.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Export transactions as CSV.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- CSV with UTF-8 BOM so Persian opens correctly in spreadsheets; columns for date (chosen calendar and ISO), type, amount, currency, account, category, note; filters respected; saved through the system file picker.

## Acceptance criteria

- [ ] Exported rows match the filtered list; Persian text is intact.

## Tests

- Unit tests for CSV escaping and formatting.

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
