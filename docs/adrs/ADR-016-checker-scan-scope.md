# ADR-016: The standards checker scans one checkout: nested worktrees and `.claude/` are out of scope

## Status
Proposed (2026-10-07). CLAUDE.md requires an ADR for any change to `scripts/check_standards.py`.

## Context
`check_standards.py` walked every file under the repo root with `rglob`, skipping only a fixed set of directory
names. Claude Code's isolated agent worktrees live at `.claude/worktrees/<agent>/` inside the repo, each a full
checkout. The whole-repo run (pre-commit, the post-edit hook, the stop hook) then scanned every nested checkout,
reporting the vendored `design/v1/` files there as violations because the `design/v1/` exemption matches the
path prefix from the root only (18 false violations with three agents running, 2026-10-07).

## Decision
1. `.claude` joins `SKIP_DIRS`.
2. The walk prunes any directory that contains its own `.git` (file or directory): a nested checkout is checked by
   its own run of the checker, never from a parent. Implemented with `os.walk` pruning instead of `rglob`.
3. `.claude/worktrees/` is git-ignored.
Rule set, limits, exemptions and the Api.kt boundary rule are unchanged. A new self-test proves a nested checkout
and a `.claude/` file are not scanned while real files still are.

## Consequences
- Local hooks pass while agents work in worktrees; CI (a single checkout) is unaffected.
- A file hidden inside a directory that fakes a `.git` marker would escape the whole-repo scan. The pre-commit path
  (`files(args)`) still checks every staged file explicitly, and CI runs on a clean checkout, so the escape would not
  reach `dev`.
- Not checked: Windows path behavior (the project builds on macOS/Linux).
