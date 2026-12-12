# Task 026: One-time import of old bank SMS

**Milestone:** M7 Bank SMS  
**Depends on:** [025](025-receive-sms.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Import existing bank SMS once into the review queue.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- `READ_SMS` with an explanation screen; date range choice; progress; duplicates skipped; import can be run again safely without duplicates.

## Acceptance criteria

- [ ] Imported messages appear as drafts only; re-running creates no duplicates.

## Tests

- Unit tests for import logic and duplicate handling.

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

## Notes

- Permission prompts on the A54 are only opened and cancelled during testing by agents.

## Owner check

- On the A54, run the one-time import with the owner's permission and check drafts and
  duplicates. Agents only open and cancel the prompt. Never copy real SMS into the repo.
