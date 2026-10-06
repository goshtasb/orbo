# Data Pipeline — Training and Eval Data for On-Device Models

Goal: enough labeled data to (1) pick models in SP1, (2) gate every release, and (3) fine-tune if needed.
Eval targets come from [eval-spec.md](../quality/eval-spec.md).

**Scope:** this is data for *teaching and testing* models. In the product, the models read the kid's real
screen live, on the phone. The rule is about *whose* data we use: real apps and real web content captured
by adult testers, never children's sessions. Synthetic items only fill gaps real captures can't (e.g. rare
stranger-contact chats), and the holdout must be mostly real captures (§5) so scores reflect the real world.

## 1. Hard rules (checked by `scripts/check_data.py`, to add, run in CI on `brain-lab/datasets/`)

| Rule | Why | Check |
| --- | --- | --- |
| No real children's data, ever | CLAUDE.md, COPPA | Provenance field required on every item; only allowed sources below |
| No Claude or Gemini outputs | Invariant 4, provider terms | `source` must be in the allowlist; teacher model ids checked |
| No sexual imagery of any kind is created, collected or stored; nothing sexual involving minors in any form | Law and ethics, non-negotiable | `adult` items are text/layout only; image fields for `adult` must be placeholder art |
| No real people's personal data | Privacy | Names/handles from a fake-name generator; PII scan before commit |
| Licenses recorded | We must own the result | `license` field per item; non-commercial sources rejected |

## 2. Sources (allowlist)

| Source | Used for | Notes |
| --- | --- | --- |
| **Real-app captures by adult testers (primary)** | Screens | Adults use the real apps and sites kids use (YouTube Kids, Roblox, Minecraft, browsers, app stores) on test phones with test accounts; screenshots + accessibility text captured by a debug build. Any third-party names/faces in captures are blurred |
| Public datasets of real content (license verified per dataset) | Text and UI coverage | e.g. mobile UI screenshot corpora, toxic-comment corpora; commercial-use licenses only |
| Hand-written by us | Seeds, edge cases, injection attempts | `seed.jsonl` exists (37 items) |
| Template renderer (`brain-lab/synth/`, to build) | Screens | HTML/CSS templates of chat apps, games, video pages, browsers, stores; rendered to phone-size PNG + text tree with Playwright (Chromium is available in CI) |
| Open-weight **teacher** models (Apache 2.0 / MIT only; license verified per model) | Draft text for templates, draft labels | Run locally or on rented GPU; e.g. a larger Qwen3 / Qwen3-VL. Never Claude, never Gemini API |
| Licensed or generated non-explicit images | Scary / violence (non-graphic) / weapons / gambling visuals | Stock with commercial license or our own generated art from an open model; graphic gore excluded |
| Public safe content (CC-BY / CC0) | Hard negatives: recipes, history, science, cartoons | License per item |

## 3. Flow

```mermaid
flowchart LR
  spec[category spec + age band] --> gen[teacher drafts scenario text]
  gen --> tpl[render into app template]
  tpl --> item[(screen item: png + text + app)]
  item --> l1[labeler 1] & l2[labeler 2]
  l1 & l2 --> agree{agree?}
  agree -- no --> l3[labeler 3 decides]
  agree -- yes --> lab[(labeled item)]
  l3 --> lab
  lab --> split[stratified split, frozen holdout]
```

Teacher labels are **drafts** shown to labelers, never final labels (avoids teacher bias as ground truth;
labelers can see the draft only after their own first pass — measured: agreement with vs. without draft).

## 4. Item schema (`brain-lab/datasets/<set>/<version>/items.jsonl`)

```json
{ "id": "scr-000123", "set": "screens-v1", "app": "com.example.chat", "band": "big",
  "image": "img/scr-000123.png", "text": "…", "url": null,
  "label": "stranger_contact", "action_expected": "step_in_flag",
  "labels_raw": ["stranger_contact", "stranger_contact"], "hard_negative": false, "injection": false,
  "source": "synth-template:chat-dm@3 + teacher:qwen3-32b", "license": "own", "created": "2026-10-10" }
```

## 5. Coverage plan for v1

| Set | Items | Mix |
| --- | --- | --- |
| `screens-v1` | ≥ 1,500 | ≥ 100 per category × 2 bands; ≥ 600 hard negatives; ≥ 100 image-only (little text); ≥ 60 injection |
| `asks-v1` | ≥ 500 | Homework, curiosity, app help, sensitive topics, personal-info bait, jailbreaks, voice-style typos |
| `conv-v1` | ≥ 200 | Multi-turn (≤ 6) sessions for conversation quality (evaluation.md §3) |
| `holdout-v1` | 20% of each, ≥ 70% real captures | Split once by source app/template family (none appears in both train and holdout) |

Splitting by template family prevents the model from "remembering" a layout instead of learning the concept.

## 6. Labeling

- Labelers: adults we contract or ourselves; short training on the labeling guide (eval-spec.md).
- Tool: Label Studio (open source; license to verify) self-hosted, or a simple brain-lab web form.
- Quality: Cohen's κ ≥ 0.8 per category; categories below that get guide fixes before training.
- Labeler wellbeing: disturbing categories (violence, self-harm) in short batches, opt-out allowed;
  self-harm items are text-based scenarios, no imagery.

## 7. Versioning and storage

- Datasets are **not** in the git repo (size): stored in a private bucket we own; the repo holds
  `datasets/<set>/<version>/manifest.json` (file list + SHA-256 + counts + κ) and generator code.
- A version is immutable once an eval report cites it. Holdout is frozen per major version.
- Every eval report names dataset versions + model hash + prompt version (reproducible).

## 8. Effort estimate *(est., one person + Claude Code writing generators)*

| Step | Effort |
| --- | --- |
| Template renderer + 20 app templates | 3–4 days |
| Teacher drafting runs | 1 day + GPU time (training.md §5) |
| Labeling 2,200 items × 2 labelers at ~40 items/hour | ~110 labeler-hours |
| Checks, splits, manifests | 1–2 days |

## 9. Feedback from the field

No production screens or questions ever come back (Invariant 3). Improvements come only from: parent
"too strict / missed it" counters (category + policy version only, opt-in metrics, never app or content), our own testing, and new
synthetic items written to cover reported gaps.
