#!/usr/bin/env bash
# Point this clone's git hooks at the versioned .githooks/ directory.
# Run once per clone (and per worktree): scripts/install-hooks.sh
set -euo pipefail
cd "$(dirname "$0")/.."
chmod +x .githooks/* 2>/dev/null || true
git config core.hooksPath .githooks
echo "core.hooksPath = $(git config core.hooksPath)"
