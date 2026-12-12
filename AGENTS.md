# AGENTS.md: rules for AI agents and contributors

This file is the single rulebook for every AI agent (and human) working in this repository,
including free coding models such as Gemini, Kimi, Jules and Codex.
Read it fully, then read [docs/ROADMAP.md](docs/ROADMAP.md), before you change anything.

## 1. Project goal

Nagikura (凪蔵, "calm storehouse") is a **personal finance app: money that doesn't stress you out.**

Current status: **planning**. Features, platform and tech stack are not decided yet.
See [docs/VISION.md](docs/VISION.md) and [docs/DECISIONS.md](docs/DECISIONS.md).
Do not pick a stack, add build files, or add features on your own.

Work only on the milestone task the owner named for you, and follow its task file or issue exactly.
If something in the task is unclear or missing, ask through your pull request rather than guessing.

## 2. Tech stack

> **TBD.** Decided by the owner after planning. Stack, language, platform and dependencies go here.

## 3. Build, run and test commands

> **TBD.** Filled in once the stack is chosen.

Until then there is no build. For every change, still run the privacy check:

```
scripts/check-private.sh
```

## 4. Design system

> **TBD.** Decided by the owner after planning.

## 5. Coding conventions

- Small files and clear names beat clever code. Comment the *why*, not the *what*.
- Make the smallest change that fully solves the task. Don't add options, settings or
  dependencies the task did not ask for.
- **Edit, don't regenerate.** Change only the lines you need. Run `git diff --stat` before
  committing: a large diff on a file you only meant to touch is a red flag; stop and ask.
- Keep lines at 100 characters or fewer in Markdown.
- Never log personal or financial data.

## 6. Testing expectations

- **Tests must pass before you open a PR** (once a test suite exists).
- Every bug fix gets a regression test when the code can be tested.
- Say exactly how a change was checked, with one of: **verified on the device**,
  **verified in the browser**, **unit tests only**, or **not tested**. Never write "works" or
  "verified" without saying how, and never describe a test run or screenshot you did not make.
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

**Financial data:** never commit real financial data: bank statements, receipts, account or card
numbers, balances, transactions, salaries or exports. Tests, fixtures, screenshots and sample
files use **synthetic sample data only**.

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

Secrets live only in local environment variables or gitignored files (`.env`, `secrets.*`).
`scripts/check-private.sh` scans for common key formats and fails on any match.
**The owner rejects any PR that contains a secret.** If a key is ever committed, say so in the PR,
and the owner revokes and replaces it; deleting it in a later commit is not enough.

## 9. Workflow (mandatory)

1. **Read first:** `AGENTS.md`, then [docs/ROADMAP.md](docs/ROADMAP.md), then your milestone task.
2. **Branch per task:** `agent/<agent-name>/<topic>`, e.g. `agent/gemini/expense-list`.
   Start from the latest `origin/main` (`git fetch origin && git checkout -b agent/<agent-name>/<topic> origin/main`),
   in your own git worktree when you work on a shared machine.
3. **One PR at a time.** Open one PR, then stop and wait for review and merge before starting the
   next task.
4. **Small PRs.** One topic per PR, near a **~600 changed-line budget**. Split bigger work into
   several PRs and say so first.
5. **Open a PR to `main`.** Explain what and why, link the milestone task or issue, and say how
   it was checked.
6. **Update docs in the same PR:** tick the item in [docs/ROADMAP.md](docs/ROADMAP.md) and update
   the matching doc when behaviour or plans change.
7. **Never push to `main`. Never merge. Never force-push**, and never rebase work that is already
   pushed.
8. **Commit messages:** imperative and short, e.g. `docs: add roadmap outline`.
   **No `Co-Authored-By` or other AI/agent trailers** in commits.
9. If you are unsure, ask through the PR (or an issue labelled `question`) instead of guessing.

## 10. PR checklist

- [ ] Branch is `agent/<agent-name>/<topic>`, from the latest `origin/main`, and targets `main`
- [ ] One focused topic, near the ~600-line budget; no unrelated changes
- [ ] The milestone task was followed exactly; open questions are asked in the PR, not guessed
- [ ] `scripts/check-private.sh` passes
- [ ] No secrets, keys, tokens, agent logs, personal data or real financial data added
- [ ] Tests added or updated and passing (once a test suite exists)
- [ ] Checked how, stated honestly
- [ ] docs/ROADMAP.md and the relevant docs updated
- [ ] No co-author or AI trailers in commits
