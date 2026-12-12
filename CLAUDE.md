@AGENTS.md

# Quick rules (repeated on purpose)

- Milestone mode (Kimi in fcc-claude only): one branch `agent/kimi/mN-<slug>` per milestone, from the
  latest `origin/main`, and **one draft pull request per milestone**. Details: AGENTS.md section 9a.
- Inside a milestone, do the **first unchecked task** in `tasks/PROGRESS.md`, then **immediately the
  next**, without waiting for "next".
- One task at a time, one tool call at a time. Never use the Task/Agent tool or subagents. No parallel anything.
- Per task: run its Verify commands and `scripts/check-private.sh` (CI is unavailable, so these are the
  gate), tick PROGRESS.md, one commit `task NNN: <summary>` on the milestone branch, push the branch.
  After the first task open the draft PR (`gh pr create --draft`, title `MN: <milestone name>`, body with
  `Closes #NNN` per finished task); after later tasks update its body (`gh pr edit`).
- **Never push to `main`, never merge, never mark a PR ready, never force-push.** Only the owner reviews
  and squash-merges.
- No AI, tool or model attribution in commits or PR text. Keep the git hooks active
  (`scripts/install-hooks.sh`); never bypass them.
- **Never touch the wiki (`~/Work`) and never run any `obsidian-wiki` or wiki skill command**, not even at
  the end of a milestone. The owner's other assistant handles the wiki.
- Stop at a milestone end (summary in the draft PR, left as a draft), when the previous milestone's PR is
  not merged yet, when blocked after 3 attempts, on a failed push, or when a task needs the owner and
  cannot be skipped.
- Nagisumi and Kakehashi are read-only references. Other agents use branches and pull requests
  (AGENTS.md section 9).
