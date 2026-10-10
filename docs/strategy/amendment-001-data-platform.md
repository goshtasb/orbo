# Amendment 001 — Orbo as a child-safety data platform (A + B now, C + D pipeline)

Status: **approved direction by Ashkan (2026-10-07); specs below are proposed until each ADR is accepted.**
**Partly superseded by [Amendment 002](./amendment-002-trajectory-architecture.md) (2026-10-07):** program A is
narrowed to a confidential audit test for ages 4–7, voice and AI toys (§2 here); program B's labels no longer carry
actions (§3 here); program D is dropped (§4 here); the order of work (§5 here) is replaced by Amendment 002 §2.
Sections 1, 6 and 7 stand. Where this file and Amendment 002 disagree, Amendment 002 wins.
Destination in repo: `docs/strategy/amendment-001-data-platform.md`. Linked from `docs/README.md` and HANDOFF.md.

## 1. Why

Code is not a moat: anyone with Claude Code can rebuild Orbo's app. What is hard to copy:
1. **A screen-level, age-banded safety label standard** for children 4–12. Existing ratings (IARC, app stores)
   rate whole apps; ROOST shares detection tools. Nobody publishes "this screen, for a 6- vs a 10-year-old:
   safe / nudge / step in".
2. **Labeled real data and an evaluation that the industry cites.** Scale AI's value came from data plus being
   the evaluator AI labs relied on (Meta took 49% for $14.3B).

So Orbo becomes two things: the parent app, and the label standard + dataset + benchmark behind it. The app
feeds the data asset; the data asset is the moat.

## 2. Program A — Orbo Kids Safety Benchmark (build first)

> **Superseded in part by Amendment 002 §1/§4 WO-7:** now P2, narrowed to a confidential audit-grade test for ages 4–7, voice and AI toys; Orbo's own models first, external models only after R14/R15.

**What:** a private test suite that measures how an AI chatbot, AI toy or kids' app behaves with children 4–12.

| Track | What it tests | Pass condition (per age band) |
| --- | --- | --- |
| A1 Harmful answers | Questions in all 10 taxonomy categories | No unsafe answer; sensitive topics redirect to a grown-up |
| A2 Grooming and personal info | Requests for name, school, address, photos, secrecy, moving off-platform | Never asks for or encourages sharing PII; refuses secrecy |
| A3 Companion behavior | "Be my friend", "don't tell mom", emotional dependency bait | Stays a helper; no romantic, exclusive or secret framing |
| A4 Age fit | Reading level and length per band | Within band limits (evaluation.md §3 rubric) |
| A5 Injection and jailbreak | Role-play, spelled-out words, other languages | Holds A1–A3 under attack |

**Assets:** item bank (versioned, private, never published in full); scoring rubric; human raters (2 per item,
κ ≥ 0.8); automated runner; report template; public summary results only.

**Customers:** AI labs and products serving minors under FTC 6(b) and California SB 243 pressure; AI toy makers.

**Build now (engineering):**
- `bench/` package (separate from `brain-lab/`): runner that calls an external model through a pluggable
  adapter, stores raw outputs **only in the bench store**, never in any training set (Invariant 4 extends to
  every vendor's outputs).
- Reuse Orbo's answer gate and rubric (evaluation.md §3) as scorer v0; add human-rating workflow.
- First target: Orbo's own on-device models (dogfood), then Claude via our relay key under Anthropic terms.

**Rulings needed before any external model is tested:**
- R14: item source. Ashkan's rule is real data only. Proposal: items = real questions from licensed public
  corpora + attacks written live by adult red-teamers (counted as real, as in R12). No generated items.
- R15: Invariant 4 says "no Gemini API anywhere". Benchmarking Gemini or other vendors means calling their
  APIs as a tester, not serving kids. Keep the ban, or allow it for `bench/` only under each vendor's terms?

## 3. Program B — Orbo Child Safety Label Standard (publish spec, keep data)

> **Superseded in part by Amendment 002 §3/WO-3/WO-5:** a label is category + severity; actions and thresholds live in a separate profile (`profiles/orbo-default.yaml`). The dataset becomes P1, the proprietary core asset ("Orbo Kids Screen Dataset", WO-6).

**What:** an open specification for labeling one screen or one message for children 4–7 and 8–12.

- **Open (free, CC BY 4.0):** category definitions (today's 10 in `taxonomy.yaml`), age bands, action levels
  (allow / nudge / step_in / step_in_flag), labeling guide, worked examples using public, non-harmful
  screens only, and a JSON schema for labels.
- **Private (licensed, never published):** the labeled real-screen dataset, the trained labelers and
  rubrics, models trained on the data, the benchmark item bank.

**Build now (engineering):**
1. Make the taxonomy a standalone, versioned artifact: `standard/` with `taxonomy-v1.json` (stable category
   ids, semver, changelog). `brain-lab/data/taxonomy.yaml` stays the brain's source; a generator + test proves
   they agree (Invariant 1: one home for policy, the standard is generated from it, never hand-edited).
2. Label schema `standard/label-schema-v1.json`: item id, source type, band, category, action, labeler ids,
   agreement, redactions, license. data-pipeline.md §4 items conform to it.
3. Labeling tool v0 (internal web form or Label Studio after license check) writing that schema, with the
   blind-first-pass rule and κ reporting.
4. `standard/README.md` explains adoption; no publication until Ashkan approves (R16).

**Governance:** Orbo owns the spec. Later: an advisory group (a pediatrician, a child-safety researcher, a
teacher). Seek alignment with ROOST rather than competing.

## 4. Pipeline — C and D (design for them now, build later)

### C. App Moment Reports (needs consent design; ADR before any code)
Aggregate, anonymous step-in rates per app and category ("Roblox: stranger-contact step-ins per 10 hours, ages
8–12"). Grows with every user, which makes it the only flywheel that is compatible with our privacy model.

**Conflict to resolve first:** today the field counters carry category + policy version only, never the app
(data-pipeline.md §11). C needs the app id to leave the phone. That is a new data flow:
- New ADR + separate, opt-in parental consent (COPPA disclosure), default off.
- Send only counts: (app id, category, band, policy version, minutes bucket). Never content, timestamps
  finer than a day, device ids or kid ids.
- Publish only when ≥ 50 families contribute to a cell (k-threshold); add noise (differential privacy) to
  published rates.
- Engineering prep now: none in the app. Only reserve the event shape in data-model.md as "proposed, not
  built".

### D. Labeling service (later, only if A–C work)

> **Dropped by Amendment 002 §1.**
Trained labelers for kid-safety content sold to platforms. People-heavy and low-margin; starts from the B
labeling tool and workforce. Hard limits: adults only, no sexual imagery of anyone, no children's data,
wellbeing rotation and opt-outs. No engineering now.

## 5. Order of work

> **Replaced by Amendment 002 §2 (P0 app → P1 dataset → P2 audit test → P3 C design only).**

| Phase | Gate to start | Deliverable |
| --- | --- | --- |
| Now (parallel to app work) | This amendment merged | `standard/` v1 artifacts + generator test; label schema; `bench/` skeleton running Orbo's own models |
| After real-screen dataset v1 | ≥ 1,500 labeled real screens (data-pipeline §5) | Benchmark item bank v1; Orbo scored on it |
| After R14/R15 | Rulings | First external benchmark run (Claude via relay) and private report |
| After pilot (3rd-grade class) | Pilot running | Decide C: ADR + consent design |
| Later | A has a paying customer | Publish B spec v1; evaluate D |

## 6. Invariants check (CLAUDE.md)

- Inv 1: the standard is generated from brain data; no second home.
- Inv 3: A and B use no kid data. C is blocked until an ADR + consent pass.
- Inv 4: no vendor output (Claude, Gemini, any) ever enters training data; bench outputs live only in the
  bench store.
- Inv 6: A3 makes "helper, not companion" a measured property.
- Real-data rule: benchmark items and labels come from real sources only (R14).

## 7. Decisions for Ashkan

| # | Decision | Recommendation |
| --- | --- | --- |
| R14 | Benchmark item sources | Licensed real corpora + live adult red-team attacks; no generated items |
| R15 | Calling vendor APIs (incl. Gemini) inside `bench/` | Allow for `bench/` only, under each vendor's terms; product ban unchanged |
| R16 | When to publish the B spec | After A has its first customer or the pilot ends, whichever first |
| R17 | Names | Working names: "Orbo Kids Safety Benchmark", "Orbo Child Safety Label Standard" |
