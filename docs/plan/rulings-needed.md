# Rulings — Decided and Open

Ruled by Ashkan 2026-10-06: R1, R2, R4, R5, R6 accepted as recommended; R3 reopened by ADR-006; R7 open.

| # | Decision | Options | Recommendation | Blocks |
| --- | --- | --- | --- | --- |
| R1 ✅ | Browser default for kids | (a) Site allowlist only: kid can open only sites the parent approved. Deterministic, tier A. (b) Filtered web: any site, rules step in on matches. Tier B/C, can miss unknown sites. | (a) as default for both age bands; (b) available as a parent opt-in for big kids | Setup screen, brain default (`siteMode`) |
| R2 ✅ | How Orbo answers free questions | LLM answers are never fully deterministic. (a) No free answers in v1: scripted library only. (b) On-device model at temperature 0 + deterministic answer gate. (c) Plus opt-in Claude, same gate. | (b)+(c), promising parents "every answer is checked before Orbo says it", never "answers are deterministic" | Ask Orbo feature, relay |
| R3 ↻ | Statistical model in the guardian (reopened: ADR-006 proposes a stricter-only vision model in v1, gated by SP1) | (a) None in v1: rules + allowlists only. (b) Stricter-only add-on later. | (a) for v1; revisit after SP1 with (b) | SP1 scope |
| R4 ✅ | Taxonomy sign-off | The 10 categories, each age band's action and threshold (`brain-lab/data/taxonomy.yaml`) | Approve as is, or mark changes | Policy v1.0.0 freeze |
| R5 ✅ done (policy 1.1.0) | Leetspeak (`p0rn`, `s3x`) | (a) Global number-to-letter folding (breaks real numbers and prices). (b) Explicit rule variants for known evasions. | (b) | Rule authoring |
| R6 ✅ | Default allowlist in setup | Start empty (parent picks every app) vs. suggested kid apps pre-checked | Empty, with a suggested list the parent taps to add | Setup UX |
| R8 | Personalization bounds (docs/ml/personalization.md) | How far parent feedback can loosen soft categories | `loosen_max` 1,000 bp, `tighten_max` 2,000 bp; hard lines (adult, self_harm, stranger_contact) never loosen | Personalization build (after ADR-006) |
| R9 | Model memory plan (docs/ml/model-architecture.md §3) | (A) one vision model for screens and answers; (B) separate text model loaded per question | (A), unless SP1 shows answers are too weak | SP1 scope |
| R10 | Training budget | Rent GPUs only if SP1 misses a gate | Cap at $150 for v1; ask before opening any GPU account | Fine-tuning |
| R11 | Real kids' data for training | (a) Never; (b) opt-in with separate parental AI-training consent (COPPA allows; breaks Invariant 3) | (a) for v1 | Data pipeline (docs/ml/data-pipeline.md §6) |
| R12 | Staged chats on real apps | Adult testers conversing in real game chats to capture stranger-contact screens: counts as real data? | Yes (real app, real UI, adults only) | `stranger_contact` coverage |
| R13 ✅ (policy 1.1.2) | Home of kid-facing app lines that are not guardian lines (time warning, time's up, fail closed for K5/F1) | (a) `app` section in `brain-lab/data/orbo_lines.yaml`, generated like step-in lines (Invariant 1); (b) `strings.xml` | (a), ruled by Ashkan 2026-10-06 | K5, F1 (Round 2) read `Policy.appLines` |
| R14 | Benchmark item sources (amendment 001 §2) | Real-data rule applies. (a) Real questions from licensed public corpora + attacks written live by adult red-teamers (counted as real, as R12). (b) Any generated or templated items. | (a); no generated items | First benchmark item bank; any external model run |
| R15 | Calling vendor APIs (incl. Gemini) inside `bench/` (amendment 001 §2) | Invariant 4 bans Gemini anywhere. (a) Keep the ban everywhere. (b) Allow vendor APIs for `bench/` only, as a tester under each vendor's terms; product ban unchanged; outputs live only in the bench store. | (b) | First external benchmark run (Claude via relay first) |
| R16 | When to publish the B label-standard spec (amendment 001 §3) | (a) After program A has its first customer. (b) After the pilot ends. (c) Now. | Whichever of (a) or (b) comes first; nothing published before | `standard/` publication, CC BY 4.0 release |
| R17 | Names (amendment 001 §7) | Working names "Orbo Kids Safety Benchmark" and "Orbo Child Safety Label Standard" vs. other | Keep the working names until a trademark check | Public summary results, spec cover |
| R18 | Trademark search for "Orbo" and the character (amendment 002 §5) | (a) Search now (USPTO, EUIPO, app stores, domains) and record results in `docs/compliance/`; (b) defer to pre-release | (a) before the pilot: the name goes on consent screens, the store listing and any publication | Public name, store listing, publication of standard/results |
| R19 | Dataset storage provider (amendment 002 WO-6) | Private encrypted bucket with access logs: options compared in the WO-6 proposal (e.g. object storage from Cloudflare, Backblaze, AWS, Google; region, encryption, audit log, cost) | Proposal arrives with WO-6; Ashkan chooses | WO-6 dataset engine |
| R20 | Pilot distribution path (amendment 002 WO-2) | (a) Play internal testing (needs the parked Play developer account); (b) Firebase App Distribution (adds a Google SDK: check S-05 §3 data-collecting SDK rule); (c) signed APK by direct link/QR | Proposal arrives with WO-2; Ashkan chooses | WO-2 pilot readiness |
| R7 | App id / package name | `com.orbo.app` placeholder (used by the brain as the launcher id) | Pick the final id before first Play upload (needs a domain you own) | Play internal testing |

## Open
- **ADR-006** (deterministic guardrails, intelligent behavior): confirm or amend.
- **R7** final app id. **R8–R12** ML defaults and data (docs/ml/).
- **R14–R17** amendment 001 (data platform): item sources, vendor APIs in `bench/`, spec publication, names. Until R14/R15: `bench/` runs Orbo's own on-device models only; nothing for program C (D is dropped by amendment 002).
- **R18–R20** amendment 002: trademark search, dataset storage provider, pilot distribution path. **ADR-012/013/014** (WO-3/6/7) proposed with their work orders; ADR-015 (C) later.
- **Amendment 003 (2026-10-10):** **ADR-019** kid-device lock, **ADR-020** pairing + E2E relay + Invariant 3 wording, **ADR-021** time; relay host for dev; second Android device for the parent role (else emulator). Decided: kid's own device first, normal install, no Max lock, no pilot/store/crash-server work until the PRD v2 local success criteria pass.
- ~~UI/UX approval~~ approved 2026-10-06 (U1–U6 as recommended).
- **Anthropic account**: cost estimate in [anthropic-costs.md](./anthropic-costs.md); connect when you approve.
- **ADR-009** iOS screen visibility (screen recording + Screen Time shields): proposed; confirm before SP5.
- **Apple Family Controls** entitlement request (long lead time; only needed for iOS).

## Parked by decision
- **Lawyer**: no counsel for now; we research and document compliance ourselves (Ashkan, 2026-10-06).
- **Google Play developer account**: last step before release, not needed for local device testing.
