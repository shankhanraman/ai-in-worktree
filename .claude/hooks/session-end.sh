#!/usr/bin/env bash
set -euo pipefail

MAIN_WORKTREE=$(git worktree list 2>/dev/null | head -1 | awk '{print $1}')
SUMMARY_DIR="$MAIN_WORKTREE/.claude/summaries"
mkdir -p "$SUMMARY_DIR"
SUMMARY_FILE="$SUMMARY_DIR/session-$(date +%Y%m%d-%H%M).md"

cat > "$SUMMARY_FILE" << SUMMARY
# Session summary — $(date '+%Y-%m-%d %H:%M')

Worktree: $(pwd)
Branch:   $(git branch --show-current 2>/dev/null || echo unknown)

Files changed this session:
$(git diff --name-only HEAD 2>/dev/null | head -30 || echo none)

## Rules to add to CLAUDE.md
<!-- If Claude made a mistake, add the rule here and copy to CLAUDE.md -->

SUMMARY

echo "Session summary written to $SUMMARY_FILE"
