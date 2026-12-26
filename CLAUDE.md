# Orbo — Agent Constraints

Orbo Kids: a parent turns it on, hands over their phone, and Orbo keeps the child inside approved apps,
helps them, steps in on unsafe screens, and leaves the parent a summary. Proprietary. Private repo.
New to the repo: read HANDOFF.md first (reading order, current state, first tasks).

## ACCEPTANCE CRITERIA — all must hold before you report anything "done"
1. The Orbo Invariants (standards/05) checked IN WRITING before the first line of code: name which ones the
   change touches and how it stays compliant.
2. Every claim cites file:line / test / eval report / sha, AND names what was not checked.
3. Every bug fix has a passing repro test with the defect's verbatim input.
4. `python3 scripts/check_standards.py` passes with zero violations. CI must be green.
5. Brain changes: follow docs/contracts/brain-algorithm.md exactly (ADR-005: deterministic, integer-only,
   fail-closed). Edit policy only in brain-lab/data, regenerate, and keep reference + Kotlin parity green. The
   eval report must show no drop in caught % and no rise in false-alarm % for either age band.
6. Nothing pushed past `dev`. No store release, no `main` push without explicit written approval.
7. FIXED MEANS TESTED: a red test anywhere = no new work until it is green.
ANY FAIL → the task is NOT done. Report it as not done.

## THE ORBO INVARIANTS — verify BEFORE writing code (full text: standards/05-child-safety-privacy.md)
1. ONE HOME: safety policy (categories, thresholds, patterns, Orbo lines) lives only in the brain data files.
2. FAIL CLOSED: any failure in the guardian path returns the child to an approved app. Never allow by default.
3. KID DATA STAYS ON THE PHONE: screen text, images, audio, questions, answers are never stored, logged or
   sent anywhere, except the opt-in text-only cloud question through the relay.
4. CLAUDE OUTPUTS ARE NEVER TRAINING DATA. No Gemini API anywhere.
5. CONSENT BEFORE ANYTHING; monitoring is always visible.
6. ORBO IS A HELPER, NOT A COMPANION: no secrets from parents, no personal-info asks, no engagement hooks.
REQUEST VIOLATES AN INVARIANT → REFUSE. Name the invariant. Propose the compliant design.

## MANDATE: FACTUAL REPORTING — findings, plans, file lists and estimates are CLAIMS
- Search the whole repo (brain/, android/, ios/, relay/, brain-lab/, docs/) before saying anything is absent.
- Search by symbol, never by filename. Check git (`git log -S`, `git log -- <path>`) before concluding history.
- Code beats docs: when they disagree, the code is the fact and the disagreement is the finding.
- Re-derive, never recall: enumerate affected files by search when you name them.
FORBIDDEN: "it does not exist." REQUIRED: "I did not find it in <named scope>."

## ENVIRONMENTS — NON-NEGOTIABLE
- Branches: `dev` = development, `main` = release. PUSH TO `dev` ONLY. `main` needs Ashkan's written approval.
- Relay: `relay-dev` for development; `relay-prod` only with written approval. State the target before deploying.
- Never use real children's data in development, tests or evals. Models train and are evaluated on REAL data
  only (adult-captured real apps/sites, licensed real datasets); never mock or generated data (docs/ml/data-pipeline.md).

## CONVENTIONS
- `standards/00-manifest.md` is the source of truth for how code is written. READ IT FIRST for any
  architectural, refactoring or feature task, then the sub-standards it routes you to. Never duplicate
  standards rules into this file.
- S-04 governs every autonomous run: resume from the event log, hunks not rewrites, checkpoint before risky
  commands.
- 200 LINES is the strong default for source, tests and docs (config ≤100). Over 200 → one-line
  justification at the top (`over-200: <reason>`). See standards/02 §3.
- Architecture, network, security and flows: `docs/architecture/`. Decisions: `docs/adrs/`.
- `docs/strategy/competitor-learnings.md` §3 ("Do not copy") is BINDING; items marked Needs UX / Needs ADR wait for
  Ashkan's ruling.
- UI/UX: build only what `docs/ux/` specifies and `design/` approves (visual values: `design/v1/README.md`).
  No screen, copy or flow that isn't in the approved spec. `design/v1/` is vendored and read-only (ADR-008).
- Enforcement: `scripts/check_standards.py` runs after every edit (`.claude/settings.json` hook), on
  pre-commit, and in CI. Do not bypass or weaken it; changing the checker requires an ADR.

## COMMANDS
python3 scripts/check_standards.py            # standards gate (whole repo)
python3 scripts/gen_brain.py                  # regenerate Kotlin policy + golden fixtures after ANY data change
cd brain-lab && python3 -m pytest -q         # reference brain tests
cd brain-lab && python3 -m orbo_brain.evaluate  # eval report
./gradlew :brain:jvmTest                      # Kotlin brain: unit + golden parity (JDK 17: docs/onboarding/dev-setup.md)
./gradlew :android:app:assembleDebug :android:app:testDebugUnitTest   # Android app (JAVA_HOME + ANDROID_HOME set)
# relay/ commands are added with that module.

@AGENTS.md
