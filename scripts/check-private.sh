#!/usr/bin/env bash
# Fails if a tracked file (or an extra file you pass in) contains a private detail from the
# owner's own setup: private or VPN IPs, and similar, or a secret such as an API key or token.
# The owner's own patterns live in .private-patterns (gitignored, one extended regex per line,
# # for comments), so the patterns themselves never reach GitHub.
# Usage: scripts/check-private.sh [extra-file ...]
set -euo pipefail
cd "$(dirname "$0")/.."
pat="${PRIVATE_PATTERNS:-.private-patterns}"
list=$(mktemp); trap 'rm -f "$list"' EXIT

# Built-in rules (always on): private and VPN IPv4 ranges. Use 192.0.2.x / 198.51.100.x /
# 203.0.113.x (documentation ranges) in examples instead.
cat > "$list" <<'RULES'
(^|[^0-9.])10\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}([^0-9]|$)
(^|[^0-9.])192\.168\.[0-9]{1,3}\.[0-9]{1,3}([^0-9]|$)
(^|[^0-9.])172\.(1[6-9]|2[0-9]|3[01])\.[0-9]{1,3}\.[0-9]{1,3}([^0-9]|$)
(^|[^0-9.])100\.(6[4-9]|[7-9][0-9]|1[01][0-9]|12[0-7])\.[0-9]{1,3}\.[0-9]{1,3}([^0-9]|$)
RULES

# Built-in secret rules (always on): API keys, tokens and private keys. These fail the check too.
cat >> "$list" <<'RULES'
(^|[^A-Za-z0-9])sk-(proj-|ant-|or-)?[A-Za-z0-9_-]{20,}
(^|[^A-Za-z0-9])gh[pousr]_[A-Za-z0-9]{30,}
github_pat_[A-Za-z0-9_]{30,}
AIza[0-9A-Za-z_-]{35}
xox[abposr]-[A-Za-z0-9-]{10,}
[Bb]earer[[:space:]]+[A-Za-z0-9._~+/=-]{20,}
-----BEGIN[[:space:]]([A-Z]+[[:space:]])*PRIVATE[[:space:]]KEY-----
(api[_-]?key|apikey|secret[_-]?key|access[_-]?token|auth[_-]?token|client[_-]?secret)["']?[[:space:]]*[:=][[:space:]]*["']?[A-Za-z0-9_./+=-]{12,}
AKIA[0-9A-Z]{16}
hf_[A-Za-z0-9]{30,}
RULES

if [[ -s "$pat" ]]; then
  grep -vE '^\s*(#|$)' "$pat" >> "$list" || true
else
  echo "check-private: no pattern file ($pat); only the built-in rules run. Ask the owner for the full check." >&2
fi

found=0
if git grep -nIiE -f "$list" -- . ':!.private-patterns'; then found=1; fi
for f in "$@"; do
  if grep -nHIiE -f "$list" "$f"; then found=1; fi
done
if [[ $found -ne 0 ]]; then
  echo "check-private: private details or secrets found above. Remove or genericize them before pushing;" >&2
  echo "if a real key was ever committed, revoke it too." >&2
  exit 1
fi
echo "check-private: clean."
