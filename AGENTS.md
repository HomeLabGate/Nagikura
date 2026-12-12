# AGENTS.md: rules for AI agents and contributors

This file is the single rulebook for every AI agent (and human) working in this repository,
including free coding models such as Gemini, Kimi, Jules and Codex.
Read it fully, then read [docs/ROADMAP.md](docs/ROADMAP.md) and your task file in
[tasks/](tasks/README.md), before you change anything.

## 1. Project goal

Nagikura (凪蔵, "calm storehouse") is a **personal finance app for Android: money that doesn't
stress you out.** It is local-first, supports any currency (kept separate), and is Persian and
English with Jalali and Gregorian calendars.

The owner's decisions are in [docs/DECISIONS.md](docs/DECISIONS.md), the features in
[docs/VISION.md](docs/VISION.md), and the plan in [docs/ROADMAP.md](docs/ROADMAP.md).

Work only on the task the owner named for you, and follow its task file and GitHub issue exactly.
If something in the task is unclear or missing, ask through your pull request rather than guessing.
Don't add features, settings or dependencies the task did not ask for.

## 2. Tech stack

- **Android**, Kotlin, Jetpack Compose (Material 3 as a base, themed with Nagikura tokens),
  Coroutines and Flow. Gradle Kotlin DSL with a version catalog (`gradle/libs.versions.toml`).
- **Same toolchain as Nagisumi:** AGP 9.5.1, Kotlin 2.4.21, Gradle 9.9.1, Compose BOM 2026.09.00,
  **minSdk 33, compileSdk 37, targetSdk 37**, Java 17. Change versions only together with Nagisumi.
- Storage: **Room + SQLCipher** (encrypted database); DataStore for settings. Database key kept
  with the Android Keystore.
- **No network** for core features, no server, no analytics, ads or crash-reporting SDKs.
- Manual dependency injection (an `AppContainer`), no Hilt/Dagger.
- Planned application id: `app.nagikura` (debug builds `app.nagikura.debug`).
- Test device: Samsung Galaxy A54.
- License: **GPL-3.0-or-later**. Every new source file (Kotlin, KTS, scripts) starts with:
  ```
  // SPDX-License-Identifier: GPL-3.0-or-later
  // Copyright (C) 2026 Pourya FA
  ```
  (scripts: `# SPDX-License-Identifier: GPL-3.0-or-later`). Dependencies must be GPL-3.0
  compatible and listed in `THIRD_PARTY_NOTICES.md`.

## 3. Build, run and test commands

Available once task 001 (Gradle skeleton) is merged. Until then only the privacy check runs; CI skips the build while the Gradle wrapper is missing:

```
./gradlew :app:assembleDebug        # build the debug APK
./gradlew testDebugUnitTest         # JVM unit tests
./gradlew lintDebug                 # Android lint
scripts/check-private.sh            # privacy guard (works now)
```

CI runs build, unit tests, lint and the privacy guard on every pull request, plus a gitleaks
secret scan. All of it must be green before review.

## 4. Design system

See [docs/design/design-system.md](docs/design/design-system.md).

- **Base: Kakehashi's design** (layout, typography, shapes, icons, components): true-black canvas,
  charcoal surfaces, warm off-white ink, rounded cards and pills, 48 dp touch targets, serif
  titles. Kakehashi uses platform views; port its tokens and patterns to Compose as the design doc
  describes. Nagisumi's ink-and-paper style is not used.
- **Switchable Liquid Glass themes** from
  [docs/design/liquid_glass_color_palette_guide.pdf](docs/design/liquid_glass_color_palette_guide.pdf):
  20 palettes, each with Light and true-black OLED Dark, plus System. A theme model and tokens, a
  settings picker with live preview.
- Glass (blur and translucency) only for navigation, floating controls, menus and overlays, with
  an opaque fallback and a reduced-transparency option.
- Use tokens (`NkColors`, `NkType`, `NkShape`, `NkSpace`) only. Never hard-code colors or sizes in
  feature code.

## 5. Coding conventions

- Small files and clear names beat clever code. Comment the *why*, not the *what*.
- Make the smallest change that fully solves the task.
- **Edit, don't regenerate.** Change only the lines you need. Run `git diff --stat` before
  committing: a large diff on a file you only meant to touch is a red flag; stop and ask.
- Lines 100 characters or fewer. No wildcard imports. No `!!` in production code. No blocking I/O
  on the main thread.
- Stateless composables plus a ViewModel per screen; `rememberSaveable` for UI state that must
  survive rotation.
- **Strings:** all user-facing text in `strings.xml`, in **English (`values`) and Persian
  (`values-fa`)**. No hard-coded UI text. Use `start`/`end`, never `left`/`right`.
- **Money:** store amounts as integer minor units with an ISO 4217 currency code. Never add
  amounts of different currencies; totals are per currency. Format numbers for the UI language.
- **Dates:** store as a calendar-independent value; display in Jalali or Gregorian by the user
  setting, through the shared date utilities.
- Never log personal or financial data, SMS contents or keys.

## 6. Testing expectations

- **Tests must pass before you open a PR.**
- Unit tests for money, dates, database, parsers and other logic; Compose UI tests where useful.
- Every bug fix gets a regression test when the code can be tested on the JVM.
- Use **synthetic sample data only** in tests, fixtures and screenshots.
- Say exactly how a change was checked, with one of: **verified on the A54**,
  **unit tests only**, or **not tested**. Never write "works" or "verified" without one of these,
  and never describe a test run or screenshot you did not make.
- Every claim in a PR description, roadmap or doc must match the code in that PR.

## 7. PRIVACY RULE (mandatory)

**Never commit any detail of the owner's own setup.** That includes:

- personal domains and **subdomains**, server hostnames and URLs
- IP addresses (LAN, VPN, public), ports of real services
- usernames, account names, emails other than a public contact one
- VPN, router or network details
- passwords, tokens, keys, certificates

Write generic text instead: `https://example.com`, `192.0.2.10` (documentation range).
The bare domain `homelabgate.lol` and the phone model (Galaxy A54) are fine to mention.

**Financial data:** never commit real financial data: bank statements, real bank SMS, receipts,
account or card numbers, balances, transactions, salaries or exports. Tests, fixtures, screenshots
and sample files use **synthetic sample data only**.

**Privacy guard:** `scripts/check-private.sh` scans tracked files against built-in rules and a
local, gitignored `.private-patterns` file (one extended regex per line). Run it before every push.
If `.private-patterns` is missing you only get the built-in rules; ask the owner. Never commit
`.private-patterns`, and never print its contents in a PR, issue or log.

## 8. SECRETS RULE (mandatory)

Agents (and humans) must **never commit**:

- API keys, tokens, passwords, cookies, private keys or certificates, including the owner's own
  AI and coding-agent keys
- endpoints or URLs that identify a real server or a private API
- prompts, configs or transcripts that contain keys
- agent logs, session files or tool caches (`.claude/`, `.aider*`, `.cursor/`, `.gemini/`,
  `.codex/` and similar)
- personal data of the owner or anyone else

Secrets live only in local environment variables or gitignored files (`.env`, `local.properties`,
`secrets.*`). `scripts/check-private.sh` scans for common key formats and fails on any match.
**The owner rejects any PR that contains a secret.** If a key is ever committed, say so in the PR,
and the owner revokes and replaces it; deleting it in a later commit is not enough.

## 9. Workflow (mandatory)

1. **Read first:** `AGENTS.md`, then [docs/ROADMAP.md](docs/ROADMAP.md), then your task file in
   `tasks/` and its GitHub issue.
2. **Branch per task:** `agent/<agent-name>/<topic>`, e.g. `agent/gemini/001-gradle-skeleton`.
   Start from the latest `origin/main`
   (`git fetch origin && git checkout -b agent/<agent-name>/<topic> origin/main`),
   in your own git worktree when you work on a shared machine.
3. **One PR at a time.** Open one PR, then stop and wait for review and merge before starting the
   next task.
4. **Small PRs.** One task per PR, near a **~600 changed-line budget**. If a task turns out bigger,
   split it and say so first.
5. **Open a PR to `main`.** Explain what and why, link the task and issue (`Closes #N`), and say
   how it was checked.
6. **Update docs in the same PR:** tick the task in [docs/ROADMAP.md](docs/ROADMAP.md) and update
   the matching doc when behaviour or plans change.
7. **Never push to `main`. Never merge. Never force-push**, and never rebase work that is already
   pushed.
8. **Commit messages:** imperative and short, e.g. `task 001: add Gradle skeleton`.
   **No `Co-Authored-By` or other AI/agent trailers** in commits, and no "Generated by" lines in
   PR descriptions.
9. If you are unsure, ask through the PR (or an issue labelled `question`) instead of guessing.

## 10. PR checklist

- [ ] Branch is `agent/<agent-name>/<topic>`, from the latest `origin/main`, and targets `main`
- [ ] One task, near the ~600-line budget; no unrelated changes
- [ ] The task file was followed exactly; open questions are asked in the PR, not guessed
- [ ] `scripts/check-private.sh` passes
- [ ] No secrets, keys, tokens, agent logs, personal data or real financial data added
- [ ] Build, unit tests and lint pass
- [ ] New strings exist in English and Persian; layouts work in RTL
- [ ] New source files carry the SPDX header
- [ ] Checked how, stated honestly
- [ ] docs/ROADMAP.md and the relevant docs updated
- [ ] No co-author or AI trailers in commits
