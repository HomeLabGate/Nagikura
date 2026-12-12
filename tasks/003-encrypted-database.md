# Task 003: Encrypted database (Room + SQLCipher)

**Milestone:** M1 Foundation  
**Depends on:** [001](001-gradle-skeleton.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Set up the encrypted local database that all later data uses.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Add Room (Nagisumi uses 2.8.4) with KSP, and SQLCipher for Android, through the version catalog. List both in `THIRD_PARTY_NOTICES.md`.
- A database key generated on first run, stored encrypted with an Android Keystore AES/GCM key, never logged.
- `NagikuraDatabase` opened through SQLCipher's `SupportOpenHelperFactory`, with a schema version and exported schemas.
- A small base entity or metadata table only; feature tables come in later tasks.
- No INTERNET permission, no cloud backup of the database.

## Acceptance criteria

- [ ] The database file on disk is not readable as plain SQLite (header is not `SQLite format 3`).
- [ ] The key survives app restarts.
- [ ] Data stays after an app update.

## Tests

- Instrumented or Robolectric test: write and read a row; opening the file without the key fails; raw file header check.
- Unit test for key generation and wrapping logic where it runs on the JVM.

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

- If SQLCipher and the chosen Room version conflict, stop and ask in the PR.
