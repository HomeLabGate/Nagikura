@AGENTS.md

# Quick rules (repeated on purpose)

- Continuous mode (Kimi in fcc-claude only): do the **first unchecked task** in `tasks/PROGRESS.md`,
  then **immediately the next**, without waiting for "next". Details: AGENTS.md section 9a.
- One task at a time, one tool call at a time. Never use the Task/Agent tool or subagents. No parallel anything.
- Per task: run its Verify commands and `scripts/check-private.sh` (CI is unavailable, so these are the
  gate), tick PROGRESS.md, one commit `task NNN: <summary>` with a `Closes #NNN` line,
  `git push origin main`, a 1-2 line report.
- **Never touch the wiki (`~/Work`) and never run any `obsidian-wiki` or wiki skill command**, not even at
  the end of a milestone. The owner's other assistant handles the wiki.
- Stop only at a milestone end, when blocked after 3 attempts, on a failed push, or when a task needs the
  owner and cannot be skipped.
- Nagisumi and Kakehashi are read-only references. Other agents use branches and pull requests
  (AGENTS.md section 9).
