# Design — Orbo Kids v1 (Round 1, approved)

Approved by Ashkan 2026-10-06. Stored unchanged from the design team's export in [`v1/`](./v1/README.md)
(vendored, read-only: ADR-008). Start with [`v1/README.md`](./v1/README.md); it holds every visual value.

## What is approved to build now

| Item | Where | Notes |
| --- | --- | --- |
| Orbo character, direction 1a "Gumdrop" | `v1/assets/orbo-gumdrop/`, `v1/motion/orbo-motion-spec.json` | 1b and 1c are reference only. Do not build |
| P8 Parent home, H1 Hand-off, K1 Kid home, K2 Floating Orbo, K3 Ask Orbo, K4 Step-in/Nudge, X1 Exit, P9 Summary | `v1/screens/light/`, `v1/screens/dark/` (19 states each) | Both age bands, light and dark |
| Compose theme (color, type, dimens, theme) | `v1/android/*.kt` | Copy into `android/…/ui/theme/` and adapt (below) |
| Copy deck | `v1/android/strings.xml` | Orbo lines are verbatim and approved |
| Clickable prototype | `v1/prototype/Orbo Kids Round 1 (offline).html` | Open in a browser; works offline |

## Not approved yet (do not build)

- Oops state (proposal).
- Strings marked "PENDING COPY REVIEW" in `strings.xml` were approved by Ashkan on 2026-10-06 (PR #3) and ship.
  Future pending copy follows the same rule: debug builds only until reviewed (`src/debug/res/values/`).
- Round 2 screens: P1–P7 setup, P10 settings, K5 time's up, K6 notice, F1 fail closed; app, notification and
  Quick Settings icons. UI for these waits for Round 2.
- **Pending Round 2 visual design, built in the Round 1 language per Amendment 003 §4 (2026-10-10):** role choice,
  kid-device setup (kid pick, grown-up PIN, protections), PIN pad, kid-device parent panel. Copy in the debug pending set.
- Final Lottie files (Round 3); build from the SVG poses and motion spec until they arrive.

## What engineering must adapt when copying in

| Design file says | Repo rule | Do this |
| --- | --- | --- |
| Package `com.orbo.kids.ui.theme` | App id is a placeholder until ruling R7 | Use the app module's package; rename in one place when R7 is decided |
| `R.font.figtree_*`, `R.font.fredoka_*` | Fonts not in repo yet | Add Figtree and Fredoka (SIL Open Font License, verify the license file) to `res/font` or use downloadable fonts |
| Third-party app screens in the mock (Roblox, Minecraft…) | Stand-ins only | Never build them; real app icons come from the installed apps |
| `p9_*` and session copy | Invariant 3 | Summaries show events only: time, app id, category, duration. Never content |
| Step-in auto-return 7 s in the mock | Depends on the TTS voice | Use TTS line length + 1 s (`Motion.STEP_IN_EXTRA_AFTER_TTS_MS`) |

## Checked on intake (2026-10-06)

- Both uploaded zips were byte-identical; one copy stored.
- All 13 Orbo lines in `brain-lab/data/orbo_lines.yaml` appear word for word in `strings.xml` (checked by script).
  Three more (`orbo_time_warning`, `orbo_time_up`, `orbo_fail_closed`) come from the approved UX copy deck; since
  ruling R13 (2026-10-06) they live in the brain data too (`orbo_lines.yaml` → `app`, policy 1.1.2).
- Screens P8, K1, K4 and P9 viewed: placeholder app tiles (no real brand logos), flags use icon plus word,
  P9 shows no content. Remaining screens and the prototype were not viewed by me.
- The `.dc.html` design sources load React and fonts from public CDNs when opened; they are references and
  are never built into the app.
