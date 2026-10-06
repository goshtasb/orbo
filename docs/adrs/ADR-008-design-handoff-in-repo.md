# ADR-008: Design handoff lives in the repo, vendored and read-only

## Status
Accepted (2026-10-06). Ashkan delivered the approved Round 1 design package and asked for it to be kept
ready for the dev team.

## Context
The design team's export (Claude Design) holds the source of truth for visual values: screen PNGs, an offline
prototype, Compose theme files, a copy deck, tokens, a motion spec and Orbo vector poses. Some files exceed
our 200-line limit (a 1,911-line design-tool runtime, token and motion JSON) and cannot carry an `over-200:`
comment (JSON has no comments). Editing them to pass our gate would break their link to the design source.

## Decision
- The package is stored unchanged in `design/v1/` and treated as vendored, read-only input.
- `scripts/check_standards.py` exempts `design/v1/` (added to `DATA_EXEMPT`). Our own notes about it live in
  `design/README.md`, which the gate still checks.
- Engineering copies what it needs (theme files, strings, assets) into `android/` and adapts it there; the
  copies follow every standard (package name, no `!!`, line limits, strings in resources).
- A new design round lands as `design/v2/` (or a replacement of `v1/` in one commit), never as hand edits.

## Consequences
Designers and engineers share one pinned version. The exemption is limited to one folder of design input;
nothing in it is built or shipped as-is.

## Alternatives Considered
Keep the package outside git (rejected: the dev team needs it next to the code, versioned); reformat files to
pass the gate (rejected: diverges from the design source).
