# Kickoff prompt for Kimi K3.1 Pro in fcc-claude

This sets up Kimi K3.1 Pro (through Free Claude Code, `fcc-claude`) to build Nagikura task by task.
**Only Kimi in fcc-claude** uses this mode: one branch and **one draft pull request per milestone**,
which the owner reviews and squash-merges. Every other agent uses branches and pull requests, one task
per PR (see AGENTS.md sections 9 and 9a).

## One-time setup (owner)

1. Install Free Claude Code and start the proxy: `fcc-server` (keep it running). In the Admin UI
   (`http://127.0.0.1:8082/admin`) add your NVIDIA NIM key under Providers, and in Model Config set
   the **default model and every tier (Opus, Sonnet, Haiku)** to `nvidia_nim/moonshotai/kimi-k3.1-pro`
   (pick it from the dropdown; the exact label may differ). Routing every tier to the same model plus
   the settings below keeps it to one stream at a time. If your FCC version has a concurrency or
   rate-limit setting for the provider, set it to **1**.
2. The repo lives at `~/Projects/Nagikura`. Start `fcc-claude` from there:
   ```bash
   cd ~/Projects/Nagikura
   git pull
   ```
   If it is missing: `git clone https://github.com/PouryaFA81/Nagikura ~/Projects/Nagikura`
   (the repo is private; `gh auth login` first).
3. Read-only references that tasks mention, as siblings under `~/Projects`:
   `~/Projects/Nagisumi` (toolchain, Gradle wrapper, design tokens docs) and
   `~/Projects/kakehashi` (the base design). If one is missing, clone it:
   ```bash
   git clone https://github.com/PouryaFA81/Nagisumi ~/Projects/Nagisumi
   git clone https://github.com/PouryaFA81/kakehashi ~/Projects/kakehashi
   ```
   Never commit to them.
4. The repo ships `.claude/settings.json`, which denies the Task/Agent (subagent) tools and turns
   off Claude Code's non-essential background model calls and the wiki hooks, so no second stream
   is opened and nothing touches the wiki. It also turns off Claude Code's commit and pull request
   attribution (old `includeCoAuthoredBy` and new `attribution` keys) and denies merge, ready-for-review,
   push-to-main and force-push commands.
5. You need a JDK 17+ (21 is fine) and the Android SDK (platform 37) with `ANDROID_HOME` set.
   GitHub Actions is currently blocked by an account billing problem, so **the task's local Verify
   commands are the quality gate**; CI results don't exist until that is fixed.
6. Turn on the repository git hooks once per clone: `scripts/install-hooks.sh`. They strip AI
   attribution from commit messages and refuse commits or pushes with another author or committer.
7. Start: `fcc-claude` inside the repo folder, then paste the prompt below.

## The prompt (paste at the start of every session)

```text
You are the coding agent for Nagikura. Read CLAUDE.md and AGENTS.md fully (especially section 9a),
then tasks/PROGRESS.md.
You work on one branch per milestone and open one DRAFT pull request per milestone. Only I review
and merge. Never push to main, never merge, never mark a pull request ready, never force-push.
First make sure the hooks are active: git config core.hooksPath must print .githooks; if not, run
scripts/install-hooks.sh.
Start of a milestone: git fetch origin. Find the current milestone (first "## M" heading in
PROGRESS.md on origin/main that still has a "- [ ]" line). If the previous milestone's pull request
exists and is not merged (check with gh pr list --head <its branch> --state all), stop and tell me
it is waiting for my review. Otherwise continue on the existing agent/kimi/mN-<slug> branch if there
is one, or create agent/kimi/mN-<slug> from the latest origin/main.
Work in continuous mode: do the first "- [ ]" task, then the next, and so on without waiting for me.
Strictly one task and one tool call at a time: no subagents, no Task/Agent tool, no parallel
commands (my NVIDIA endpoint allows one stream). For each task: read its file and "Read first",
do its steps, run its Verify commands (max 3 fix attempts; CI is unavailable, so these local
commands are the gate), tick PROGRESS.md, commit "task NNN: <summary>" on the milestone branch,
git push -u origin <branch>. After the first task of the milestone open ONE draft pull request with
gh pr create --draft --base main --head <branch>, title "MN: <milestone name>", and a body listing
"Closes #NNN" for each finished task (the GitHub issue number equals the task number for tasks
001-029). After each later task update that body with gh pr edit. Never put AI, tool or model
attribution in commit messages or pull request text.
At the end of the milestone: put a short summary in the pull request body, leave it as a draft,
and STOP.
Do NOT touch the wiki (~/Work) and do not run any wiki or obsidian-wiki command at all, not even at
the end of a milestone; my other assistant handles the wiki. Stop only at the end of a milestone,
when the previous milestone is not merged yet, when blocked, on a failed push, or when a task needs
me and cannot be skipped. Start now.
```

## Continuing

Nothing to do between tasks. When the agent stops at a milestone end, the milestone is one **draft**
pull request. Review it, do the phone checks listed under `Owner check` in the task files, and merge it
yourself with **Squash and merge** (GitHub UI) or `gh pr merge <number> --squash`. Then paste the prompt
again (or type `continue`) for the next milestone. A fresh `fcc-claude` session per milestone keeps the context small and the model sharp.

Useful one-liners:

- `continue` -> carry on with the first unchecked task.
- `retry NNN` -> retry an owner-gated (`[~]`) task after you did your part.
- `stop` -> finish the current task, then only report status.
