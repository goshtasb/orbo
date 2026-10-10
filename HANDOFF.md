# START HERE — Orbo Kids handoff to Claude Code

This folder is the complete Orbo project: rules, product spec, architecture, security, ML design, approved
visual design and the working brain engine. It is the `dev` branch of the private repo `goshtasb/orbo`.

## 1. Read in this order (before writing any code)

1. [CLAUDE.md](./CLAUDE.md): acceptance criteria, the six Orbo Invariants, environments, commands.
2. [standards/00-manifest.md](./standards/00-manifest.md), then the standards it routes you to.
3. [docs/README.md](./docs/README.md): index of every spec, with status.
4. [docs/product/prd.md](./docs/product/prd.md) (v2: kid's own device first; v1 kept as [prd-v1.md](./docs/product/prd-v1.md)) and
   [nfr.md](./docs/product/nfr.md): what to build, budgets.
5. [docs/architecture/](./docs/architecture/system.md): system, network, security, flows, data model.
6. [design/README.md](./design/README.md) and [design/v1/README.md](./design/v1/README.md): approved visuals.
7. [docs/plan/milestones.md](./docs/plan/milestones.md) and [rulings-needed.md](./docs/plan/rulings-needed.md).
8. [docs/strategy/amendment-002-trajectory-architecture.md](./docs/strategy/amendment-002-trajectory-architecture.md):
   the current trajectory (P0–P3), target architecture and work orders WO-1..WO-8. It supersedes the conflicting
   parts of [amendment 001](./docs/strategy/amendment-001-data-platform.md).
9. [docs/strategy/amendment-003-kids-own-devices.md](./docs/strategy/amendment-003-kids-own-devices.md): **the current
   direction (2026-10-10)**: Orbo on the kid's own device, parent app on the parent's phone, work orders K1–K7.

## 2. What exists today

| Area | State | Evidence |
| --- | --- | --- |
| Brain (deterministic guardrail engine) | Built in Python (reference) and Kotlin Multiplatform; golden parity | `brain-lab/tests` (22 pass), `brain/src/commonTest` (493 golden cases, run with a local kotlinc) |
| Gradle build `./gradlew :brain:jvmTest` | Passes locally (2026-10-06, JDK 17, Gradle 8.10.2): 7 tests, 493 golden cases | `brain/build/test-results/jvmTest/` |
| CI (`.github/workflows/`) | **Never run green** | First PR 2026-10-06 (`feature/m1-prove-build`); fix whatever fails |
| Android app (`android/`) | Skeleton: module, theme, Hilt brain binding, 7 feature slices, CI; no screens | `android/README.md`, `.github/workflows/android.yml` |
| Relay (`relay/`) | Not started; contract written | `docs/contracts/relay-api.md` |
| On-device models | Designed; none chosen, downloaded or benchmarked | `docs/ml/`, Spike SP1 |
| UX spec | Approved 2026-10-06 | `docs/ux/README.md` |
| Visual design Round 1 | Approved; Round 2 screens not designed | `design/v1/` |

## 3. First work, in order

1. **Prove the build.** Run `python3 scripts/check_standards.py`, the brain-lab tests, and
   `./gradlew :brain:jvmTest`. Fix CI until green. Rule 7: red anywhere = no new work.
2. **Android skeleton (M1).** Done 2026-10-06 (`feature/m1-android-skeleton`): `android/` module per standards/01
   (vertical feature slices, Compose, Hilt), depending on `:brain`; `design/v1/android/*` adapted into
   `shared/theme` and `res/values` per `design/README.md` → "What engineering must adapt".
3. **Spike SP2 (lock):** launcher role + screen pinning + DND on the Pixel 11 Pro XL; lock-escape test script.
4. **Round 1 screens:** P8, H1 (BiometricPrompt), K1, K2 overlay, K3, K4, X1, P9, in the build order in
   `design/v1/README.md`. Events-only session store (`docs/architecture/data-model.md`).
   Built 2026-10-06 (`feature/m1-round1-screens`, PR #3): Orbo character, P8, H1, K1, K2, K3, K4, X1, P9, session store.
   Device verification of K2/K3/X1 waits for the Pixel (with SP2).
5. **Spike SP1 (models):** run `.github/workflows/model-bench.yml`, then llama.cpp on the Pixel
   (`docs/ml/evaluation.md` §4). Write ADR-007 with the results.

Each step ends with the CLAUDE.md acceptance criteria met and a report that names what was not checked.

## 3a. Trajectory (Amendment 002, 2026-10-07)

Priority order, not to be reordered without Ashkan: **P0 app** (WO-1 pinning and escape rows, WO-2 pilot readiness) →
**P1 dataset engine** (WO-6, ADR-013) → **P2 audit test** (WO-7, ADR-014; Orbo's own models only until R14/R15) →
**P3 C design only** (WO-8, ADR-015). Structural work orders WO-3 (label/action split, ADR-012), WO-4 (band map) and
WO-5 (standard generator) follow P0. One branch and PR per work order; WO-3, WO-6 and WO-7 wait for their ADRs to be
accepted before merge. Program D is dropped. Full text: `docs/strategy/amendment-002-trajectory-architecture.md`.

**Amendment 003 (2026-10-10) updates P0:** the primary product is Orbo on the kid's own device (normal install, no
device owner). Work orders **K1 kid-device mode → K2 guardian proof → K3 PIN + tamper → K4 time → K5 pairing + relay →
K6 parent app → K7 requests**, one branch and PR each, each reported with a pass/fail table; ADR-019 (kid-device lock),
ADR-020 (pairing + E2E relay, Invariant 3 wording) and ADR-021 (time) are drafted Proposed with K1, K5 and K4. Hand-off
mode stays as built (bug fixes only). Everything else, including WO-1 (except hand-off fixes), WO-2 and WO-3–WO-8, is
paused until K1–K7 pass. Before any S10+ change, list every setting and role to be changed with its restore and get
Ashkan's OK.

## 4. Do not build yet

- Round 2 screens: P1–P7 setup, P10 settings, K5, K6, F1 and the app/notification/QS icons (not designed).
- The Oops state (proposal), strings marked pending copy review (debug builds only).
- Personalization (needs ADR-006 accepted), anything that trains a model, the relay in production.
- Any Google Play upload (parked until the last step).
- Amendment 001: no external model API call from `bench/` (incl. Claude, Gemini) and nothing for programs C or D
  until Ashkan rules on R14 and R15 and accepts the ADRs; the B spec is not published before R16.

## 5. Decisions still open (owner: Ashkan)

| Item | Blocks |
| --- | --- |
| ADR-006 (guardrails + intelligence) | Vision model in v1, personalization |
| R7 final app id (placeholder `com.orbo.app`; design files say `com.orbo.kids`) | Play upload only; use one constant |
| R8–R12 ML defaults and data rules | Personalization, training data collection |
| Anthropic API account (cost estimate in `docs/plan/anthropic-costs.md`) | Relay dev deploy, cloud help |
| Apple Family Controls entitlement | iOS (later) |
| R14–R17 (amendment 001: benchmark item sources, vendor APIs in `bench/`, when to publish the B spec, names) | First external benchmark run, spec publication |
| R18–R20 (amendment 002: trademark search, dataset storage provider, pilot distribution path) | Publication and store listing, WO-6, WO-2 |
| ADR-012 / 013 / 014 acceptance (WO-3, WO-6, WO-7); ADR-015 later (C) | Merge of those work orders |
| ADR-019 / 020 / 021 acceptance; relay host for dev (same Worker or sibling); second Android device for the parent role or emulator (amendment 003 §6) | Merge of K1, K5, K4; K5 test setup |

## 6. Non-negotiables (full text in CLAUDE.md; listed so nobody misses them)

- Push to `dev` only (feature branches → PR into `dev`). Never `main` without Ashkan's written approval.
- Kid data never leaves the phone and is never stored or logged (screen text, audio, questions, answers).
- Claude outputs are never training data; no Gemini API. Real data only for model training and eval; no
  children's data.
- Safety policy lives only in `brain-lab/data/`; regenerate with `scripts/gen_brain.py`; keep parity green.
- No UI that is not in the approved spec and design. `design/v1/` is read-only (ADR-008).
- The standards gate runs after every edit (`.claude/settings.json`); never bypass or weaken it.

## 7. Kickoff prompt for Claude Code

> Read HANDOFF.md, CLAUDE.md and standards/00-manifest.md in full, then follow HANDOFF.md §3 starting at
> step 1. Before writing code, state in writing which Orbo Invariants the change touches and how it stays
> compliant. Work on a feature branch off `dev`. Stop and report after each step with evidence (test output,
> file:line) and a list of what you did not verify.
