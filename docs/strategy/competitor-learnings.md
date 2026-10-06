# Competitor Learnings — what Orbo adopts, how, and when

Status: ruled by Ashkan 2026-10-06. A1 is a requirement for the vision detector (docs/ml/model-architecture.md §4);
A2 and A5 are scheduled in M2/M3 with a policy eval report (docs/plan/milestones.md); A3/A4 enter the SP1 benchmark
plan with their current license text checked (docs/plan/engines.md); A6 goes into docs/compliance before SP3.
Nothing marked **Needs UX** or **Needs ADR** is built without his ruling. **Section 3 ("Do not copy") is binding.**
Source research: the "Orbo Kids — Competitive Brief" doc.

**How to use this file.** Each item names the competitor feature, how Orbo adopts it inside our rules, and a
gate:
- **Build** = fits the approved UX/design and invariants; schedule it in the named milestone.
- **Needs UX** = new screen, copy or flow; goes to design Round 2 and Ashkan's approval first (CLAUDE.md).
- **Needs ADR** = architecture or policy change; write the ADR, wait for Ashkan's ruling.
Nothing here overrides CLAUDE.md, the Orbo Invariants or the eval gates.

## 1. Adopt now (fits current scope)

| # | From | Their best idea | Orbo version | Gate | Milestone |
| --- | --- | --- | --- | --- | --- |
| A1 | SafeToNet HarmBlock | Repeated-frame confirmation and temporal smoothing before acting on an image | Vision `Detector` acts on an image category only when it scores above threshold on 2 of the last 3 frames of the same screen; rules still act immediately. Cuts flicker false alarms | Build (detector internals; window size in brain data) | M3 |
| A2 | Kidas | Context signals, not keywords: "child mentions school or age to someone older" | `stranger_contact` rule families for: asking age/school/location, move-to-private ("add me on…", "DM me"), secrecy ("don't tell your parents"), gifts/Robux offers, photo requests. Policy data only | Build (policy change: eval report required) | M3 |
| A3 | Roblox PII Classifier (Apache 2.0) | ML detection of asking for or sharing personal info, incl. coded spellings | `PiiDetector` behind `Detector`, score into `stranger_contact`, capped by `model_cap_bp`. Android only until a quantized build fits iOS | Build after SP1 benchmark; verify current license text | SP1 → M3 |
| A4 | Roblox Sentinel (Apache 2.0) | Scores a whole conversation window to catch slow grooming | `ConversationDetector`: rolling window of the last N chat lines in RAM only (cleared on app switch; never stored), small sentence-embedding model. Needs real example sets (ruling R12) | Build after SP1 + datasets | M3+ |
| A5 | Canopy | Covers AI chatbots as their own risk | Default allowlist excludes general AI chat apps (ChatGPT, Gemini, Claude, Grok…); P4 shows them locked like messaging | Build (P4 locked list already in spec) | M2 |
| A6 | Bark / Qustodio | Accessibility-API disclosure that Google Play accepted for monitoring apps | Model our Play accessibility declaration and in-app disclosure on approved monitoring apps' wording; keep it in `docs/compliance/` | Build (docs) | Before SP3 |
| A7 | LivingRoom | iOS: apps stay blocked unless screen recording runs | Already ADR-009 (A). Also borrow their "always allowed" list for apps that need no monitoring (e.g. offline drawing apps) | Needs ADR-009 acceptance | SP5 |
| A8 | Roblox / GuardianGamer | Platform parental controls do part of the job (age-based chat, voice chat off) | Setup tip card per approved app: "Turn on Roblox parental controls" with steps. Static content, no account access | Needs UX (Round 2, P4) | M5 |

## 2. Adopt later (valuable, needs a decision)

| # | From | Their best idea | Orbo version | Gate |
| --- | --- | --- | --- | --- |
| L1 | SafeToNet HarmBlock | On-device nudity detection, under 40 MB | License it as `HarmBlockDetector` instead of training our own (we never collect sexual imagery). Partnership inquiry first; must send zero telemetry | Needs ADR + commercial terms (Ashkan) |
| L2 | Canopy | Blur only the harmful image instead of leaving the page | "Soft cover": blur the region and nudge, for low-severity image hits; full step-in stays for hard lines | Needs UX + ADR (overlay geometry from screenshots) |
| L3 | Bark | Tells parents *what to do* about an alert | P9 step-in card adds a one-line "How to talk about it" tip per category (copy from brain data) | Needs UX + copy review |
| L4 | GuardianGamer | One time budget shared across all games | Session limit already exists; add per-app minutes cap in P10 | Needs UX (P10 is Round 2) |
| L5 | Samsung Kids | Zero-setup hand-off with defaults | "Quick start": suggested apps pre-filtered to installed kid apps, parent confirms in one tap (R6 says start empty: revisit) | Needs ruling (R6) + UX |
| L6 | Canopy | Tamper resistance (hard to uninstall) | Uninstall protection via device admin while Orbo mode is on | Needs ADR (Play policy risk) |

## 3. Do not copy (conflicts with our rules or positioning)

| From | Feature | Why not |
| --- | --- | --- |
| LivingRoom, GuardianGamer | Screenshots or recordings uploaded to the cloud | Invariant 3: kid data never leaves the phone. This is our selling point against them |
| Bark, Aura | Message transcripts, cloud analysis | Invariant 3; P9 shows events, never content |
| Aura | "Wellbeing score", weekly engagement digests | Invariant 6: no engagement hooks; scores invite false certainty |
| HMD Fuse, Aura | Location tracking | Not modeled on purpose (data-model.md); out of v1 scope |
| Gemini / kids AI chat apps | Open-ended AI friend | Invariant 6 and FTC / SB 243 risk: Orbo is a helper, not a companion |
| Kidas | Human analysts reviewing kids' chats | Invariant 3; no human sees kid content |

## 4. Engineering notes

- Every new detector (A3, A4, L1) implements the existing `Detector` port, adds evidence only, is capped by
  brain data, and ships only with a model card (`docs/ml/model-card-template.md`) and an eval report that meets
  eval-spec.md for both age bands.
- A2 and A5 are policy and default changes: edit `brain-lab/data/`, regenerate, keep parity green, bump
  `policy.version`, attach the eval report.
- A4's rolling window is RAM only; add a test that proves nothing from it is written to disk or logs.
- Licenses: read the current license text for every third-party model before use and record it in its card
  (v2 Roblox releases were not license-checked yet).

## Sources
[HarmBlock](https://safetonet.com/harmblock/how-harmblock-works/) · [Kidas](https://datainnovation.org/2025/07/5-qs-with-ron-kerbs-ceo-at-kidas/) ·
[Roblox PII Classifier](https://huggingface.co/Roblox/roblox-pii-classifier) · [Sentinel](https://github.com/Roblox/Sentinel) ·
[Roblox safety models via ROOST](https://about.roblox.com/newsroom/2026/08/roblox-open-source-safety-models-roost) ·
[Canopy](https://canopy.us/parental-control-app/) · [LivingRoom](https://apps.apple.com/us/app/livingroom-for-families/id6748762489) ·
[GuardianGamer](https://guardiangamer.com/) · [Aura](https://www.aura.com/online-wellbeing) ·
[Samsung Kids](https://www.mmguardian.com/blog/samsung-kids-mode) ·
[Google Play accessibility policy](https://www.xda-developers.com/google-trying-limit-apps-accessibility-service/)
