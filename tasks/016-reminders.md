# Task 016: Reminders for bills

**Milestone:** M4 Recurring bills and savings goals  
**Depends on:** [015](015-recurring.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Remind the user before a bill is due.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Local notifications a chosen number of days before due; notification permission (Android 13+) explained in the app before asking.
- Works after reboot.

## Acceptance criteria

- [ ] Reminders fire on time on the A54; without permission the app still shows upcoming bills.

## Tests

- Unit tests for reminder time calculation.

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

## Owner check

- On the A54, check a reminder fires on time and after a reboot. Agents only open and cancel the
  notification permission prompt; they never grant or deny it.
