# Task 005: Jalali and Gregorian date utilities

**Milestone:** M1 Foundation  
**Depends on:** [004](004-i18n-rtl.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Shared date code so every screen shows dates in the calendar the user chose.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Pure Kotlin conversion between Gregorian and Jalali (Solar Hijri), including leap years.
- A calendar setting: Jalali or Gregorian, defaulting to Jalali when the language is Persian.
- Formatting of dates and month names in English and Persian (Persian digits in Persian), week start Saturday for Jalali.
- Parsing of typed dates in both calendars.

## Acceptance criteria

- [ ] Known dates convert correctly in both directions, including Nowruz and leap-year Esfand 30.
- [ ] All screens will use this shared code; no hand-built date strings.

## Tests

- Unit tests with a table of known date pairs, month boundaries, leap years, and formatting in both languages.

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

- If a date library is used, it must be GPL-compatible and listed in THIRD_PARTY_NOTICES.md.
