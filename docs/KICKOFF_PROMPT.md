# Kickoff prompt for Kimi K3.1 Pro in fcc-claude

This sets up Kimi K3.1 Pro (through Free Claude Code, `fcc-claude`) to build Nagikura task by task.
It is the same setup as Nagisumi v2. **Only Kimi in fcc-claude** works directly on `main`; every
other agent uses branches and pull requests (see AGENTS.md sections 9 and 9a).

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
   is opened and nothing touches the wiki.
5. You need a JDK 17+ (21 is fine) and the Android SDK (platform 37) with `ANDROID_HOME` set.
   GitHub Actions is currently blocked by an account billing problem, so **the task's local Verify
   commands are the quality gate**; CI results don't exist until that is fixed.
6. Start: `fcc-claude` inside the repo folder, then paste the prompt below.

## The prompt (paste at the start of every session)

```text
You are the coding agent for Nagikura. Read CLAUDE.md and AGENTS.md fully (especially section 9a),
then tasks/PROGRESS.md.
Work in continuous mode: do the first "- [ ]" task, then the next, and so on without waiting for me.
Strictly one task and one tool call at a time: no subagents, no Task/Agent tool, no parallel
commands (my NVIDIA endpoint allows one stream). For each task: read its file and "Read first",
do its steps, run its Verify commands (max 3 fix attempts; CI is unavailable, so these local
commands are the gate), tick PROGRESS.md, commit "task NNN: <summary>" with a "Closes #NNN" line
(the GitHub issue number equals the task number for tasks 001-029), git push origin main, print a
1-2 line report, continue.
Do NOT touch the wiki (~/Work) and do not run any wiki or obsidian-wiki command at all, not even at
the end of a milestone; my other assistant handles the wiki. Stop only at the end of a milestone,
when blocked, on a failed push, or when a task needs me and cannot be skipped. Start now with the
first "- [ ]".
```

## Continuing

Nothing to do between tasks. When the agent stops at a milestone end, review the summary, do the
phone checks listed under `Owner check` in the task files, then paste the prompt again (or type
`continue`). A fresh `fcc-claude` session per milestone keeps the context small and the model sharp.

Useful one-liners:

- `continue` -> carry on with the first unchecked task.
- `retry NNN` -> retry an owner-gated (`[~]`) task after you did your part.
- `stop` -> finish the current task, then only report status.
