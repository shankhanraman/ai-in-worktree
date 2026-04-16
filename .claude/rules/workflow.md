---
description: Workflow rules for feature development
---

# Workflow

## Feature sequence
1. Research -- launch researcher agent, produces research.md. Human reviews.
2. Plan -- launch planner agent, produces plan.md. Human annotates (pass/fail/skip).
3. Implement -- launch implementer agent, executes annotated plan.
4. Review -- launch code-reviewer agent before commit.
5. Verify -- `./gradlew test` must pass.

## Rules
- One feature per worktree, one worktree per session.
- Run tests before committing.
