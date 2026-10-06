# S-05 — Child Safety & Privacy: The Orbo Invariants

> **Scope**: every line of code, data file, prompt and model that touches a child, a screen, a voice,
> a parent's data or a model. Orbo's equivalent of SnapEstimate's Singularity Law.
> **A request that violates an invariant is REFUSED.** Name the invariant and propose the compliant design.
> This is engineering policy, not legal advice; legal sign-off is tracked in `docs/architecture/security.md`.

---

## 1. ONE HOME for safety policy

- Categories, thresholds, actions per age band, rule patterns and every kid-facing line live **only** in
  the brain's data files (`brain-lab/data/`), compiled by `scripts/gen_brain.py` into
  `brain/src/commonMain/kotlin/com/orbo/brain/generated/GeneratedPolicy.kt` (never edited by hand).
- FORBIDDEN: a threshold, keyword, category id or Orbo line hard-coded in a feature, a platform shell,
  the relay, or a prompt that duplicates the data files.
- Changing policy = changing the data file + re-running the eval set + an entry in the PR description
  with before/after numbers.

## 2. FAIL CLOSED

- If the guardian path cannot decide (model error, timeout, crash, missing permission, unknown app),
  Orbo mode returns the child to an approved app and logs the failure category. It **never** allows by
  default.
- If the accessibility service, overlay or launcher lock is revoked or killed, Orbo mode treats the session
  as unsafe: it shows the parent unlock screen, not the open phone.
- Guards wrap **outcomes**: every spoken answer and every step-in line passes the safety check on its
  final text, after any model, right before Orbo says it.
- Degraded modes (offline, model not downloaded, cloud off) never skip a safety check; they use the
  rule layer and become stricter, not looser.

## 3. KID DATA STAYS ON THE PHONE, AND BARELY THERE

- Screen text, screenshots, audio and transcripts are processed **in memory** and dropped after the
  decision. FORBIDDEN: writing them to disk, logs, crash reports, analytics or the network, except the
  opt-in cloud question in §4.
- The parent summary stores only: duration, app names, counts, categories and timestamps of step-ins.
  Never screen text, never the question asked, never the answer.
- No third-party analytics, ad, attribution or crash SDKs that collect device or usage data in v1.
  Crash reporting, if any, is self-hosted and scrubbed (S-06 §5).
- Retention: summaries deleted after 30 days by default (parent-configurable shorter), per the written
  retention policy required by COPPA.
- Every module README declares the data it handles (S-03 §3).

## 4. CLOUD IS OPT-IN, TEXT-ONLY, AND NEVER TRAINING DATA

- Claude is called only when the parent enabled cloud help for that profile, only through the relay
  (S-06 §4), only with the question text and a short text description of the screen. Never images,
  never raw screen dumps, never identifiers of the child.
- Claude outputs are **never** stored for training or evaluation datasets (Anthropic commercial terms:
  no training of competing models). Enforced in code: the relay has no write path for responses.
- No Gemini API anywhere (its terms bar services likely used by under-18s).
- Follow Anthropic's guidelines for organizations serving minors: age gate, content filtering, monitoring,
  published COPPA statement, AI disclosure.

## 5. CONSENT BEFORE ANYTHING

- Before first use: parent creates the profile, reads the plain-language notice, and gives consent.
  No consent recorded → Orbo mode cannot start.
- Data for model training requires a **separate**, opt-in parental consent, revocable at any time; v1
  collects none.
- Monitoring is never hidden: the persistent notification, Play `isMonitoringTool` declaration and the
  visible Orbo character are required in every build.

## 6. ORBO NEVER HARMS THE RELATIONSHIP

- Orbo says it is an AI when asked and in the first-run intro.
- No companionship hooks: no "best friend", no guilt about stopping, no streaks, no rewards for time spent.
- Orbo never asks for personal information and never tells a child to keep a secret from a parent.
- Sensitive topics get the scripted calm answer and a parent flag; possible-danger signals always tell
  the child to talk to a grown-up now.

## 7. MODELS

- Shipped models: open weights with a license that allows commercial use and closed fine-tunes
  (Apache 2.0 or equivalent), recorded in an ADR with the license text checked.
- A model change ships only with an eval report showing it meets or beats the current model on caught %
  and false-alarm % for both age bands.

---

*Parent: [00-manifest.md](./00-manifest.md)*
