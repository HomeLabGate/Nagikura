# Task 022: Bank SMS parser framework

**Milestone:** M7 Bank SMS  
**Depends on:** [011](011-transactions.md)  
**Size:** one PR, near the ~600 changed-line budget

## Goal

A framework that turns a bank SMS into a draft transaction.

## Read first

- `AGENTS.md` (rules) and `docs/ROADMAP.md`
- `docs/DECISIONS.md` and `docs/VISION.md`

## Scope

- Parser interface: sender, body, received time in; result out (bank, type, amount, currency, account hint, balance if present, date).
- Normalization of Persian/Arabic digits and letters, thousands separators, rial/toman.
- Registry of bank parsers; unknown formats return 'not parsed'.

## Acceptance criteria

- [ ] Parsers never crash on unexpected text.
- [ ] Nothing is saved automatically.

## Tests

- Unit tests with synthetic messages, including malformed ones.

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
