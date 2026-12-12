# Task 024: SMS review queue

**Milestone:** M7 Bank SMS  
**Depends on:** [023](023-iranian-bank-formats.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Let the user confirm, edit or dismiss drafts before saving.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Queue of parsed drafts; confirm saves a transaction, edit then confirm, dismiss removes.
- Duplicates detected and flagged.

## Acceptance criteria

- [ ] No draft becomes a transaction without confirmation.

## Tests

- DAO tests; unit tests for duplicate detection.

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
