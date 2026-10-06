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
| R7 | App id / package name | `com.orbo.app` placeholder (used by the brain as the launcher id) | Pick the final id before first Play upload (needs a domain you own) | Play internal testing |

## Open
- **ADR-006** (deterministic guardrails, intelligent behavior): confirm or amend.
- **R7** final app id.
- **UI/UX** approval.
- **Anthropic account**: cost estimate in [anthropic-costs.md](./anthropic-costs.md); connect when you approve.
- **Apple Family Controls** entitlement request (long lead time; only needed for iOS).

## Parked by decision
- **Lawyer**: no counsel for now; we research and document compliance ourselves (Ashkan, 2026-10-06).
- **Google Play developer account**: last step before release, not needed for local device testing.
