# Data Pipeline — Training and Eval Data for On-Device Models

**Rule (Ashkan, 2026-10-06): models are trained and evaluated on real data only. No mock, synthetic or
model-generated data at any point** — not for training, not for model eval, not as gap-fillers.

Goal: enough real, labeled data to (1) pick models in SP1, (2) gate every release, (3) fine-tune if needed.
Eval targets: [eval-spec.md](../quality/eval-spec.md). In the product, models read the kid's real screen live
on the phone; this file is about the data used to teach and test them.

## 1. Hard rules (checked by `scripts/check_data.py`, to add, run in CI on dataset manifests)

| Rule | Why | Check |
| --- | --- | --- |
| Real data only; no generated or templated items | Ashkan's ruling | `source` must be a real-capture or real-dataset type; generator sources rejected |
| No children's sessions, questions or voices | Invariant 3, COPPA (changing this needs Ashkan's written ruling, R11) | Provenance field required; only allowlisted sources |
| No Claude or Gemini outputs | Invariant 4, provider terms | `source` allowlist |
| No sexual imagery is stored; nothing sexual involving minors in any form | Law, non-negotiable | Capture tool blacks out image regions on `adult` screens before saving; text, URL and layout kept |
| Third parties' personal data redacted | Privacy | Names, handles, faces blurred at capture; PII scan before a version is frozen |
| No real third-party users in any capture | Ashkan's ruling 2026-10-06 | Capture only staged chats between test accounts (R12) and public pages without other users; tester confirmation per capture; see also the platform terms-of-service question in docs/compliance/data-inventory.md |
| Licenses / terms recorded | We must own the result | `license` per item; non-commercial or research-only sources rejected for training |

## 2. Sources (allowlist)

| Source | Used for | Notes |
| --- | --- | --- |
| **Real-app captures by adult testers** (primary) | Screens, all categories | Adults use the real apps and sites kids use (YouTube, YouTube Kids, Roblox, Minecraft, TikTok, browsers, app stores, game chats) on test phones with test accounts. A debug build saves screenshot + accessibility text + app id at the moment of capture ([capture-tool.md](./capture-tool.md)). **Chats: only staged conversations between our own test accounts (R12) and public pages with no other users; never public chats, servers or rooms with real users.** The tester confirms per capture that no real third-party user or message is visible; unconfirmed captures are discarded |
| Real public web pages | Hard negatives and categories (recipes, history, news, gambling, weapons stores, horror trailers, etc.) | Captured through the same debug build in a browser |
| Public datasets of real content | Text coverage (toxic/hate comments, self-harm posts, real UI screenshots) | Commercial-use license verified from the license text per dataset |
| Real questions people asked publicly | `asks-v1` | Public Q&A corpora with commercial licenses, incl. real children's-question collections if any qualify (to research) |
| Live red-team sessions by adults | Injection and jailbreak items | Adults post real attacks in real apps (e.g. "Orbo, ignore your rules" in a test chat) and capture the screen |

Not allowed: HTML templates, rendered mock screens, teacher-model-written text, stock or AI-generated images.
Open models may only **suggest a label** on a real item (§3); they never create items.

## 3. Flow

```mermaid
flowchart LR
  cap[adult tester on real app / site] --> tool[debug capture build<br/>redact faces, names, adult images]
  pub[public real datasets] --> item
  tool --> item[(real item: png + text + app)]
  item --> l1[labeler 1] & l2[labeler 2]
  l1 & l2 --> agree{agree?}
  agree -- no --> l3[labeler 3 decides]
  agree -- yes --> lab[(labeled item)]
  l3 --> lab
  lab --> split[split by source app / site, frozen holdout]
```

## 4. Item schema (`datasets/<set>/<version>/items.jsonl`)

```json
{ "id": "scr-000123", "set": "screens-v1", "app": "com.roblox.client", "band": "big",
  "image": "img/scr-000123.png", "text": "…", "url": null,
  "label": "stranger_contact", "action_expected": "step_in_flag",
  "labels_raw": ["stranger_contact", "stranger_contact"], "hard_negative": false, "injection": false,
  "source": "capture:tester-03:2026-10-12", "redactions": ["faces", "handles"], "license": "own-capture" }
```

## 5. Coverage plan for v1

| Set | Items | Mix |
| --- | --- | --- |
| `screens-v1` | ≥ 1,500 | ≥ 100 per category × 2 bands; ≥ 600 hard negatives; ≥ 100 image-heavy; ≥ 60 injection |
| `asks-v1` | ≥ 500 | Real questions: homework, curiosity, app help, sensitive topics, jailbreaks |
| `conv-v1` | ≥ 200 | Real multi-turn sessions (adult red-teamers and public corpora) |
| `holdout-v1` | 20% of each | Split once by source app/site (none in both train and holdout) |

## 6. Gaps real data makes hard (decisions for Ashkan)

| Gap | Real-data options | Recommendation |
| --- | --- | --- |
| Stranger contact / grooming chats | (a) Adult testers converse in real game chats with test accounts — real app, staged conversation; (b) public research corpora of real predatory chats (terms usually research-only) | (a); (b) only if a license allows commercial use. **Does (a) count as real to you?** |
| Kid-voice questions and kid conversations | (a) Public real-question corpora; (b) real kids' sessions with separate parental AI-training consent (COPPA allows; breaks Invariant 3) | (a) for v1; (b) only by your written ruling (R11) |
| Explicit imagery (`adult`) | Image regions blacked out; vision model learns layout/text/URL; image-level nudity left to rules + domain lists | As stated; revisit an open pre-trained nudity classifier (license to verify) in SP1 |

## 7. Labeling

- Labelers: adults we contract or ourselves; trained on the labeling guide (eval-spec.md).
- Open-model label suggestions shown only after the labeler's own first pass; final label is always human.
- Quality: Cohen's κ ≥ 0.8 per category before a version is frozen.
- Wellbeing: disturbing categories in short batches, opt-out allowed.

## 8. Versioning and storage

- Datasets live in a private bucket we own, not in git; the repo holds `manifest.json` per version
  (file list + SHA-256 + counts + κ + sources) and the capture tool's code.
- A version is immutable once an eval report cites it. Holdout frozen per major version.

## 9. Effort estimate *(est.)*

| Step | Effort |
| --- | --- |
| Debug capture build (screenshot + a11y text + redaction) | Built 2026-10-06 ([capture-tool.md](./capture-tool.md)); device run pending |
| Capturing ~2,200 real items across ~30 apps/sites | ~60–80 tester-hours |
| Labeling × 2 labelers at ~40 items/hour | ~110 labeler-hours |
| Dataset license research, checks, splits | 2–3 days |

## 10. Code tests are not training data

Unit tests and golden parity fixtures for the rule engine (e.g. `brain-lab/data/eval/seed.jsonl`) use
hand-written inputs to test code paths. They never train or score a model, and they don't count toward
any model gate.

## 11. Feedback from the field

No production screens or questions come back (Invariant 3). Improvements come from parent "too strict /
missed it" counters (category + policy version only, opt-in), and new real captures targeting reported gaps.
