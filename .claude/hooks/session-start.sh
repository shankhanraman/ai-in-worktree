#!/usr/bin/env bash
set -euo pipefail

echo "=== SESSION START — $(date '+%Y-%m-%d %H:%M') ==="
echo ""

CURRENT_DIR=$(pwd)
MAIN_WORKTREE=$(git worktree list 2>/dev/null | head -1 | awk '{print $1}')

if [ "$CURRENT_DIR" = "$MAIN_WORKTREE" ]; then
  echo "Worktree: MAIN"
else
  echo "Worktree: $CURRENT_DIR (isolated feature session)"
fi

echo "Branch:  $(git branch --show-current 2>/dev/null || echo unknown)"
echo ""
echo "All active worktrees:"
git worktree list 2>/dev/null || true
echo ""
echo "Changed files vs HEAD:"
git diff --name-only HEAD 2>/dev/null | head -20 || true
echo ""
echo "Last 3 commits:"
git log --oneline -3 2>/dev/null || true
echo ""
echo "Reminder: read CLAUDE.md before making changes."
