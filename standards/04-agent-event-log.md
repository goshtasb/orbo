# S-04 — Deterministic Event-Log & State-Replay (agent operating standard)

> **Scope**: every autonomous agent run against this repository (Claude Code sessions, headless builds,
> CI agents). Adapted from SnapEstimate S-04 (operator directive, 2026-09-26, Ashkan); the directive's
> rules are kept, the homes of the log are Orbo's.

---

## 1. The directive (summary of the adopted rules)

1. **Resume & replay**: at the start of a run, read the existing event log, accept logged *tool results*
   as truth for their moment, do not redo a logged milestone whose inputs are unchanged, and continue
   from the step after the last successful milestone.
2. **Token conservation**: never re-read a file or tree that has not changed; edit with hunks, not whole
   rewrites; keep commentary minimal in the tool loop.
3. **Crash-safe checkpoints**: before any command that can fail, time out or change state, emit
   `[CHECKPOINT: Step X of Y - Intent: <description>]`. On failure, record the error verbatim, fix the
   isolated cause, resume from that checkpoint. Never restart from step 1.
4. **Flow**: parse input → check the log → fast-forward → execute the next atomic step → emit checkpoint
   and state delta → repeat.

---

## 2. Where the event log lives (One Home)

| Milestone kind | Home (append-only) |
| --- | --- |
| Repository truth | git history on `dev`, merged through CI-gated PRs |
| Agent run steps, checkpoints, errors | `runs/<yyyy-mm-dd>-<slug>/run.log` (gitignored locally, attached to the PR) |
| Build and test results of record | CI run for the commit sha |
| Model and eval results | `brain-lab/reports/<date>-<model>.md`, one per benchmark run, never edited |
| Decisions | `docs/adrs/` |
| Result of a run | `DONE.md` or `BLOCKED.md` in the run folder, with evidence |

No parallel log, cache or milestone file may be created beside these.

---

## 3. Reconciliation with the verification laws (this section wins)

1. **Accept past results only as tool results at their timestamp.** A logged claim ("fixed", "passes")
   stays a claim until its gate is re-measured on the current sha.
2. **"Don't re-run what succeeded" governs continuity, never a verification gate.** Any change to code,
   data files, thresholds, prompts or models re-arms every gate that reads it: unit tests, parity tests,
   the eval set, lock-escape tests.
3. **Skip ahead only after checking the log is current.** Confirm the sha the last milestone names is the
   sha you stand on (`git rev-parse HEAD`, `git status --short`).
4. **Git operations count as modification.** After checkout, merge or rebase, re-read what changed.
5. **Hunks only.** Whole-file writes only for new files or a justified rewrite.
6. **Minimal commentary never removes evidence.** Reports keep their citations, numbers and
   "not checked" lists.
7. **Safety laws are untouched.** Replay never re-sends kid data, never re-runs a release, never pushes
   past `dev`. A logged release or store submission is a record, not an instruction.

---

## 4. Minimal startup protocol

1. Read the run log. Name the last milestone and its sha.
2. Compare with the working tree. If they differ, re-arm the affected gates.
3. Continue at the next atomic step, checkpointing before risky commands.
4. Append each state delta as a fact with the number or sha that proves it.
5. Finish with `DONE.md` or `BLOCKED.md`.

Version 1.0.0 · Created 2026-10-06 · Change through a CI-gated PR to `dev`.

*Parent: [00-manifest.md](./00-manifest.md)*
