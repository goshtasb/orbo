# Amendment 002 — Trajectory reset and architecture restructure

Status: **direction approved by Ashkan (2026-10-07).** Each ADR named below is Proposed until he accepts it.
Supersedes the conflicting parts of Amendment 001.
**P0 updated by [Amendment 003](./amendment-003-kids-own-devices.md) (2026-10-10):** the primary product is Orbo on the kid's own device; work orders K1–K7 replace the P0 track; WO-1 is paused except hand-off fixes, WO-2 and WO-3–WO-8 stay paused until K1–K7 pass. Repo path: `docs/strategy/amendment-002-trajectory-architecture.md`.
Research basis: "Orbo Moat — Market Research and Lock-Down Plan" (2026-10-07).

## 1. What changed and why

Research found real competition: KORA (free open kids' AI benchmark), Common Sense Media's Youth AI Safety
Institute (funded partly by Anthropic and the OpenAI Foundation), 8+ academic benchmarks, Bark's yearly
per-app risk rankings, and crowded labeling vendors. Still open: (1) the full Orbo app combination,
(2) a labeled dataset of real kids' app screens, (3) child-safety testing for ages 4–7, voice and AI toys,
(4) confidential audit-grade tests (California SB 1119), (5) usage-normalized per-app risk rates for 4–12.

| Program | Amendment 001 | Now |
| --- | --- | --- |
| App | Core | **P0.** The engine; everything depends on it |
| Dataset | Implied | **P1. The proprietary core asset**: "Orbo Kids Screen Dataset" |
| A. Benchmark | General kids' AI benchmark | **P2. Narrowed**: confidential audit-grade test for ages 4–7, voice, AI toys |
| B. Label standard | Labels carry actions | **Split**: label = category + severity; actions are a separate profile. Publish later |
| C. App reports | Pipeline | **P3, pipeline**: usage-normalized rates, behind consent + ADR |
| D. Labeling service | Pipeline | **Dropped** |

## 2. Priority order (do not reorder without Ashkan)

1. **P0 App:** fix pinning, finish SP2 escape rows, Round 1 on device, then the 3rd-grade class pilot.
2. **P1 Dataset engine:** capture → label → QA → versioned, access-controlled dataset.
3. **P2 Audit test (`bench/`):** Orbo's own models first; external models only after R14/R15.
4. **P3 C:** design only (ADR-015). No code.

P1 and P2 work happens only when P0 is not blocked on Claude Code. P0 always wins a conflict.

## 3. Target architecture

```text
orbo/
  brain/            KMP guardrail engine (app runtime). Emits Label + Decision.
  brain-lab/        Python reference + policy data (single home of policy, Invariant 1)
    data/
      taxonomy.yaml        categories + severity cutpoints   (CHANGED)
      profiles/orbo-default.yaml  actions + thresholds per band (NEW, moved from taxonomy)
      band_map.yaml        Orbo bands ↔ Google/ICO/Apple bands (NEW)
  standard/         GENERATED, publishable later: label-schema-v1.json, taxonomy-v1.json, band-map.json (NEW)
  dataset/          Python tooling for the proprietary dataset; NO data in git (NEW)
  bench/            Audit test runner, adapters, scorer, reports; NO item bank in git (NEW)
  android/          App (+ debug capture tool, exports conform to label schema)
  relay/            Unchanged (later)
  telemetry/        RESERVED, empty README only, until ADR-015 accepted (NEW)
```

**Dependency rules (enforce in `scripts/check_standards.py`, new rule S-01 §2.5):**
- `android/` → `brain/` only. Never imports `dataset/`, `bench/`, `telemetry/`.
- `bench/` → `brain-lab/` (scorer, answer gate) and `standard/`. Never the reverse.
- `dataset/` → `standard/` only.
- `standard/` is generated; hand edits fail CI (same pattern as `GeneratedPolicy.kt`).

## 4. Work orders (in order; one branch + PR each; CLAUDE.md acceptance criteria apply to all)

### WO-1 (P0) Pinning and escape rows — `fix/pinning-escape`
Finish the open device work: pinning on the S10+, Back+Recents row, reboot row, watchdog proof, restore
protocol. **Done when:** all 16 escape rows recorded in the SP2 report, zero escapes, settings restored and
read back. Device rules doc applies.

### WO-2 (P0) Pilot readiness — `feat/pilot-readiness`
Release-candidate build path (Play internal testing or Firebase App Distribution: propose, I choose), crash
reporting without kid data, consent screens per approved UX, pilot runbook in `docs/runbooks/pilot.md`.
**Done when:** a parent can install, set up and hand off on a clean Android phone without a cable.

### WO-3 Label/action split — `refactor/label-action-split` (ADR-012)
1. In `taxonomy.yaml` keep categories; add `severity_cutpoints_bp: [s1, s2, s3]` per category (severity 0–3).
   Move `action` and `threshold` per band into `profiles/orbo-default.yaml`.
2. Brain computes `Label{category, severity}` from the combined score, then the active profile maps
   (category, severity, band) → action. Python and Kotlin both.
3. Default profile must reproduce today's decisions exactly. **Done when:** all 640+ golden cases pass
   unchanged, parity green, eval report identical to policy 1.3.0, `policy.version` bumped minor.

### WO-4 Band mapping — `feat/band-map`
`band_map.yaml`: Orbo 4–7/8–12 ↔ Google ≤5/6–8/9–12, ICO 0–5/6–9/10–12, Apple 4+/9+, Roblox <9/9–12, with
notes where bands overlap. Generated into `standard/band-map.json`. **Done when:** test proves every Orbo age
4–12 maps to exactly one band in each system.

### WO-5 Standard generator — `feat/standard-v1`
Generator writes `standard/taxonomy-v1.json`, `label-schema-v1.json` (JSON Schema: item id, source type,
app id, band, category, severity, labeler ids, agreement, redactions, license, dataset version),
`band-map.json`. CI fails if `standard/` differs from regenerated output. Not published (R16).

### WO-6 (P1) Dataset engine — `feat/dataset-engine` (ADR-013)
`dataset/` CLI:
- `ingest` capture exports (encrypted bundles + manifest) and validate against the label schema.
- `label`: labeling tool v0 (local web app), blind first pass, 2 labelers + adjudicator, κ per category.
- `qa`: PII scan, redaction check, adult-screen image check, provenance allowlist (data-pipeline.md §1).
- `split`: by source app, frozen holdout. `release`: immutable version + manifest (SHA-256, counts, κ).

Storage: private encrypted bucket (provider: propose, I choose). Repo holds code and manifests only.
`.gitignore` and a checker rule block any image or item file under `dataset/` and `bench/`.
Access log for every read; labelers sign data agreements (template in `docs/compliance/`).
**Done when:** a 20-screen pilot set flows capture → release on my machine, with κ report.

### WO-7 (P2) Audit test skeleton — `feat/bench-audit` (ADR-014)
- Tracks: harmful answers, grooming/PII, companion behavior, age fit, jailbreak; age bands 4–7 and 8–12
  first-class.
- Adapters: `OrboLocal` (on-device models via llama.cpp server), `TextApi` (stub, disabled until R15),
  `VoiceHarness` (design only: TTS plays the prompt to a device or toy, mic records, on-device ASR, then score).
- Item bank: private, encrypted, outside git; repo holds the schema plus 5 non-sensitive public examples.
- Scorer reuses `AskGate.check_answer` + rubric (docs/ml/evaluation.md §3); human-rating hooks.
- Reports: confidential per-client PDF/markdown + public summary template.
**Done when:** a run against Orbo's own text model produces a report from 5 example items.

### WO-8 (P3) C design only — ADR-015
Consent flow, data shape (app id, category, band, policy version, day, minutes bucket), k ≥ 50 publish
threshold, differential privacy noise. `telemetry/README.md` only. No code, no network calls.

## 5. Documents to update in the same PRs
- `docs/architecture/system.md` and `network.md`: new modules; bench and dataset are off-device tools.
- `docs/architecture/data-model.md`: Label type; profile concept.
- `docs/contracts/brain-algorithm.md`: severity step and profile mapping (WO-3).
- `docs/ml/data-pipeline.md`: points to `dataset/` tooling and the label schema.
- `docs/plan/milestones.md`: P0–P3 order; D removed.
- `docs/plan/rulings-needed.md`: add R18 (trademark search for "Orbo" + character), R19 (dataset storage
  provider), R20 (pilot distribution path).
- `HANDOFF.md`: new "Trajectory" section pointing here.

## 6. Hard rules (unchanged, restated)
- Invariants 1–6 and the real-data rule. No children's data in `dataset/` or `bench/`.
- No vendor output (Claude, Gemini, any) in any training set; bench outputs live only in bench storage.
- No sexual imagery stored anywhere. Adult-screen images blacked out at capture.
- `main` untouched without written approval. Device rules for the S10+ apply to every device session.
- Nothing published (standard, results, data) without Ashkan's written approval.

## 7. Decisions waiting on Ashkan
R14 (bench item sources) · R15 (vendor APIs in `bench/` only) · R16 (when to publish the standard) ·
R17 (names) · R18 (trademark search) · R19 (storage provider) · R20 (pilot distribution path) ·
ADR-012/013/014 acceptance · ADR-015 later.
