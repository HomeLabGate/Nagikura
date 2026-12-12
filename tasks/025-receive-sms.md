# Task 025: Read new bank SMS automatically

**Milestone:** M7 Bank SMS  
**Depends on:** [024](024-sms-review-queue.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Catch new bank SMS and add drafts to the review queue.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- `RECEIVE_SMS` receiver; only messages from known bank senders are parsed.
- An in-app explanation screen before the permission prompt; the app works fully without the permission; a setting to turn it off.

## Acceptance criteria

- [ ] A new synthetic bank SMS creates a draft, not a transaction.
- [ ] Declining the permission leaves the app working.

## Tests

- Unit tests for sender filtering and receiver logic.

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

- On the A54, send a **synthetic** test SMS from a known sender and check a draft appears. The
  owner grants the SMS permission; agents only open and cancel the prompt.
