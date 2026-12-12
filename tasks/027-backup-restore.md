# Task 027: Encrypted backup and restore

**Milestone:** M8 Backup and privacy  
**Depends on:** [003](003-encrypted-database.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Back up all data to an encrypted file and restore it.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Export through the system file picker; encryption with a user passphrase (for example Argon2id or PBKDF2 + AES-GCM).
- Restore replaces or merges, with clear confirmation; wrong passphrase fails safely.

## Acceptance criteria

- [ ] A backup restores the same data on a fresh install; wrong passphrase changes nothing.

## Tests

- Unit tests for encryption round trip, wrong passphrase, corrupt file.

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
