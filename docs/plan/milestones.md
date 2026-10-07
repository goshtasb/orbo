# Plan — Spikes, Milestones, Backlog

Durations are estimates for one developer plus Claude Code. Each milestone ends with its gate met.

## Trajectory (Amendment 002, 2026-10-07)

| Priority | Program | Work orders | Gate |
| --- | --- | --- | --- |
| P0 | App: pinning, escape rows, Round 1 on device, 3rd-grade class pilot | WO-1 `fix/pinning-escape`, WO-2 `feat/pilot-readiness` | 16 escape rows, zero escapes; a parent installs, sets up and hands off without a cable |
| — | Structure: label/action split, band map, standard generator | WO-3 (ADR-012), WO-4, WO-5 | golden cases unchanged, parity green, generated `standard/` current |
| P1 | Orbo Kids Screen Dataset engine | WO-6 `feat/dataset-engine` (ADR-013) | 20-screen pilot set capture → release with κ report |
| P2 | Audit test for ages 4–7, voice, AI toys (`bench/`) | WO-7 `feat/bench-audit` (ADR-014) | report from 5 example items on Orbo's own text model |
| P3 | C app moment reports, design only | WO-8 (ADR-015) | `telemetry/README.md` only |

P1/P2 work happens only when P0 is not blocked on Claude Code; P0 wins every conflict. Program D (labeling service) is
dropped. The milestones below (M0–M6) describe the app track (P0) and stay valid.

## M0 — Spikes (≈ 2 weeks): decide feasibility before building

| Spike | Question | Method | Exit criteria |
| --- | --- | --- | --- |
| SP1 On-device models | Can small open models see the screen and talk fast and frugally enough? | Vision: Qwen3-VL 2B, SmolVLM2 2.2B. Text: Qwen3 1.7B/4B, SmolLM3 3B (all Apache 2.0, docs/plan/engines.md). llama.cpp on the Pixel 11 Pro XL; `model-bench` for CPU baselines | Meets nfr.md budgets; ADR-007 names the models |
| SP2 Lock | Can we hold a kid in approved apps with no escapes? | Prototype launcher + pinning + DND; run lock-escape script with adults and 2 kids | Zero escapes on Pixel + 1 Samsung; list of OEM quirks |
| SP3 Play policy (moved to pre-release) | Will Play accept accessibility-based child monitoring? | Internal-testing upload once a Play account exists (last step) | Accepted to internal track, or a documented fallback |
| SP5 iOS screen visibility (ADR-009) | Can iOS Orbo read screens and step in? | ReplayKit broadcast + Vision OCR + brain in extension; Screen Time shields; test iPhone | ADR-009 exit criteria met, or iOS scope revised |
| SP4 iOS entitlement | Will Apple grant Family Controls? | Submit the entitlement request now (long lead time) | Request filed; answer tracked |

## M1 — Foundations (≈ 2 weeks)
`brain/` KMP module with parity tests green; policy generator; Android skeleton (Compose, Hilt, feature
slices); CI with all gates; encrypted stores.

## M2 — Lock and hand-off (≈ 2 weeks)
E1 setup (without final UX polish), E2 hand-off, E3 lock, E7 exit. Lock-escape suite green.
A5 (competitor-learnings): general AI chat apps are off the default allowlist and shown locked in P4 like
messaging; the list is policy data (`apps.yaml`), shipped with the policy eval report.

## M3 — Guardian (≈ 2 weeks)
E6 with rules + chosen model; fail-closed paths; `screens-v1` eval set built and gates met.
A2 (competitor-learnings): `stranger_contact` context rule families (asking age/school/location, move-to-private,
secrecy, gifts/Robux offers, photo requests) in `rules.yaml`, with before/after eval numbers in the PR.
A1: vision detector acts on an image category only with 2-of-3 frame confirmation (model-architecture.md §4).

## M4 — Orbo (≈ 2 weeks)
E4 overlay and animation, E5 Ask Orbo on-device; relay v1 + cloud help opt-in.

## M5 — Summary, rights, polish (≈ 2 weeks)
E7 summary, E8 parental rights, observability, privacy canary suite, full UX per approved spec.

## M6 — Beta (≈ 4 weeks)
Self-reviewed compliance checklist, privacy policy, Play developer account and listing (last step), 20–50 families.

## Backlog (epics → first tickets)

| Epic | First tickets |
| --- | --- |
| Brain | KMP module scaffold · port decision engine · policy codegen · parity fixtures · model detector over llama.cpp |
| Setup (E1) | Consent screen + record · profile CRUD · allowlist picker (A5: AI chat apps locked by default, policy data) · permission walkthrough |
| Hand-off (E2) | QS tile · start flow with BiometricPrompt · persistent notice |
| Lock (E3) | Launcher role · pinning · DND · reboot resume · escape suite |
| Guardian (E6) | Accessibility snapshotter · step-in overlay · return-to-app · fail-closed watchdog · A2 stranger-contact context rules (eval report) · A1 frame confirmation |
| Overlay (E4) | Floating Orbo · drag · animation states |
| Ask (E5) | STT/TTS · routing · relay client · answer safety re-check |
| Relay | /v1/token · /v1/ask · rate limit · no-body logging · deploy dev |
| Summary/Rights (E7, E8) | Session log · summary screen · export · delete · withdraw consent |
