# Task 029: App lock with biometric or PIN

**Milestone:** M8 Backup and privacy  
**Depends on:** [004](004-i18n-rtl.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Protect the app with fingerprint/face or a PIN.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Optional lock in settings; biometric through AndroidX Biometric, PIN fallback stored as a salted hash.
- Lock on leaving the app after a chosen delay; hide content in the recent-apps screen (`FLAG_SECURE`).

## Acceptance criteria

- [ ] The app asks for unlock when enabled; wrong PIN does not open it.

## Tests

- Unit tests for PIN hashing and lock timing.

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

- On the A54, check fingerprint/face unlock and the PIN fallback.
