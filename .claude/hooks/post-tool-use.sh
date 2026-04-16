#!/usr/bin/env bash
set -euo pipefail

INPUT=$(cat)
FILE=$(echo "$INPUT" | jq -r '.tool_input.path // empty')

[ -z "$FILE" ] || [ ! -f "$FILE" ] && exit 0

ext="${FILE##*.}"

case "$ext" in
  java)
    command -v google-java-format &>/dev/null && \
      google-java-format --replace "$FILE"
    ;;
  js|ts|jsx|tsx|json|css|html)
    command -v prettier &>/dev/null && \
      prettier --write "$FILE" --log-level silent
    ;;
  py)
    command -v black &>/dev/null && black -q "$FILE"
    command -v ruff  &>/dev/null && ruff check --fix -q "$FILE"
    ;;
  go)
    command -v gofmt &>/dev/null && gofmt -w "$FILE"
    ;;
  rs)
    command -v rustfmt &>/dev/null && rustfmt "$FILE"
    ;;
  md)
    if [[ "$FILE" == *"CLAUDE.md"* ]]; then
      echo "CLAUDE.md updated — commit alongside this PR."
    fi
    ;;
esac

exit 0
