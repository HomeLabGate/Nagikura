# Task 023: Iranian bank formats from synthetic samples

**Milestone:** M7 Bank SMS  
**Depends on:** [022](022-sms-parser-framework.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

Parsers for common Iranian bank SMS formats.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Parsers for the major Iranian banks' deposit and withdrawal messages, written against **synthetic** samples modelled on public formats.
- Never commit real SMS.

## Acceptance criteria

- [ ] Each supported format parses amount, type and date correctly; unsupported messages are left unparsed.

## Tests

- Unit tests per bank with synthetic samples, including edge cases.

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
