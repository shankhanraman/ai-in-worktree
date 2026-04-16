#!/usr/bin/env bash
set -euo pipefail

INPUT=$(cat)
CMD=$(echo "$INPUT" | jq -r '.tool_input.command // empty')

[ -z "$CMD" ] && exit 0

if echo "$CMD" | grep -qE "rm\s+-rf\s+/|DROP\s+DATABASE|dropdb"; then
  echo '{"decision":"block","reason":"Destructive command blocked."}'
  exit 2
fi

if echo "$CMD" | grep -q "git add" && echo "$CMD" | grep -q "secrets"; then
  if ls secrets*.properties 2>/dev/null | \
     xargs grep -lE "\.(key|secret)\s*=\s*\S{8,}" 2>/dev/null | grep -q .; then
    echo '{"decision":"block","reason":"Real credentials detected — remove before staging."}'
    exit 2
  fi
fi

exit 0
