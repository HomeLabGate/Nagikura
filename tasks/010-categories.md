# Task 010: Categories with default sets in both languages

**Milestone:** M2 Accounts and transactions  
**Depends on:** [009](009-accounts.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Default income and expense categories, editable by the user.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Default expense and income categories inserted on first run, names stored as string keys so they follow the UI language; user-created names stored as typed.
- Add, rename, reorder, archive; optional icon from the outline icon set.

## Acceptance criteria

- [ ] Defaults appear in Persian or English according to the language and switch with it until renamed.
- [ ] Renamed defaults keep their new name in both languages.

## Tests

- DAO tests; unit test for default seeding and renaming.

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
