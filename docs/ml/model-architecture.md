# ML Architecture — On-Device Models

Scope: every model except Claude. Assumes ADR-006 (proposed). Numbers marked *est.* are estimates to be
replaced by SP1 measurements on the Pixel 11 Pro XL.

## 1. Layers

```mermaid
flowchart TB
  subgraph android[Android app]
    a11y[Accessibility service<br/>text tree + takeScreenshot] --> snap[Snapshot in RAM]
    mic[Tap-to-talk mic] --> stt
  end
  subgraph ml[":ml" module — Kotlin + JNI]
    rt[llama.cpp / ggml runtime<br/>one process, one loaded model]
    vlm[Vision job]
    llm[Answer job]
    stt[STT: whisper.cpp]
    tts[TTS: Kokoro or system]
  end
  subgraph brain[":brain" (KMP, deterministic)]
    rules[rule scores] --> decide[decide]
    det[Detector port] --> decide
    gate[AskGate route + answer check]
  end
  snap --> rules
  snap -- only when §4 says --> vlm --> det
  stt --> gate -- local --> llm --> gate --> tts
  vlm --> rt
  llm --> rt
```

The brain never imports ML code. ML implements two brain ports: `Detector` (exists:
`brain/src/commonMain/kotlin/com/orbo/brain/Brain.kt:29`) and a `LocalAnswerer` (to add, same style).

## 2. Components

| Component | Runtime | Input | Output | Resident? |
| --- | --- | --- | --- | --- |
| Vision (VLM) | llama.cpp `mtmd` (model GGUF + `mmproj` GGUF) | Downscaled screenshot + snapshot text | JSON scores (prompts-and-contracts.md §1) | Loaded during Orbo mode |
| Answer (LLM) | llama.cpp | Kid question (text) + kid profile facts | JSON answer (§2) | See §3 |
| STT | whisper.cpp (ggml) | 16 kHz mono audio, ≤ 15 s, RAM only | Transcript text | Loaded on tap, unloaded after |
| TTS | Kokoro-82M (ONNX Runtime) or Android `TextToSpeech` | Approved line | Audio | Small; resident |

The VLM path needs `AccessibilityService.takeScreenshot()` (API 30+). On API 29 devices the guardian runs
rules-only and the parent sees "screen understanding unavailable on this phone" at setup.

## 3. Memory plan (NFR: ≤ 1.5 GB peak app + model)

| Option | What is resident | Est. footprint | Trade-off |
| --- | --- | --- | --- |
| **A (preferred)** | One VLM serves both screen scoring and answers | ~1.2–1.6 GB at Q4 incl. mmproj *est.* | One model to tune, ship and verify; answers limited to a 2B model |
| B | VLM resident; text LLM loaded per question | Peak = both if overlap → must serialize | Better answers, 1–3 s load per question *est.* |
| C | Text LLM only; vision off | ~1.1 GB (Qwen3 1.7B Q4) *est.* | Fallback if VLM misses budgets |

SP1 measures A first. Rules: one inference at a time (single worker thread, queue depth 1, newest wins);
`mmap` weights; KV cache capped at 2,048 tokens; unload everything on `onTrimMemory(RUNNING_CRITICAL)`
and fall back to rules (logged as `vision_degraded`, shown in the parent summary — no silent degradation).

## 4. When the vision model runs (battery)

The rule layer decides every snapshot in ≤ 5 ms. The VLM runs **only** when all hold:

1. Rules did not already step in (a model can't make a step-in stricter than a step-in).
2. The screen changed: perceptual-hash distance ≥ threshold vs. the last scored frame.
3. One of: rule score for any category is in the grey zone (> 0 and < threshold); visible text < 40
   characters (image-heavy screen); app is a browser or video app; 10 s since last VLM run on this app.
4. Rate limit: ≤ 1 run per 2 s, ≤ 20 per minute. Battery saver on → ≤ 1 per 10 s.
5. **Frame confirmation (requirement, A1 in docs/strategy/competitor-learnings.md; Ashkan 2026-10-06):** an
   image category counts as evidence only when the model scores it above threshold on 2 of the last 3 frames of
   the same screen (same app, perceptual hash within the change threshold). Window size and the 2-of-3 rule live in
   brain data (`frame_confirm`, to add), not in code. Rules still act on the first frame.

Result is asynchronous: rules answer first; the model result arrives later and can only escalate
(`Detector` combine is monotonic). Step-in deadline stays ≤ 1.5 s p95 (nfr.md).

## 5. Inference settings (fixed per model release, part of the model manifest)

| Setting | Vision job | Answer job |
| --- | --- | --- |
| Temperature | 0 (greedy) | 0.7, top-p 0.9 (variety is the point, ADR-006) |
| Output constraint | GBNF grammar from JSON schema | GBNF grammar from JSON schema |
| Max new tokens | 160 | 200 |
| Image size | Long side 896 px, then model's own resize | — |
| Threads | 4 big cores *est.*; tuned in SP1 | same |
| Timeout | 1,200 ms → result dropped | 6 s → scripted fallback line |

Grammar-constrained decoding guarantees parseable output; the parser still validates and treats any
failure as "no evidence" (vision) or "fallback line" (answers). Both paths are covered by tests.

## 6. Safety boundaries (how ML stays inside the guardrails)

| Risk | Boundary |
| --- | --- |
| Model misses unsafe content | Rules still run first; model is extra evidence only |
| Model hallucinates unsafe → over-blocking | Per-category model cap `model_cap_bp` (new brain data key, proposed 6,000) so the model alone can't pass high thresholds without corroboration, except for image-only screens; tuned by eval |
| Prompt injection from screen text | Screen text placed in a quoted data field; grammar allows only scores; output never executed |
| Harmful local answer | `AskGate.check_answer` (deterministic) before TTS; blocked → scripted line + parent flag |
| Model tampering | Signed manifest + SHA-256 before load (T9, security.md) |
| Kid data leaking | ML module has no network permission path; screenshots/audio never written to disk (lint + test) |

## 7. Model lifecycle on the phone

1. Setup: parent chooses download (Wi-Fi default). Manifest fetched from `models.orbo.app`.
2. Verify Ed25519 signature on manifest, then SHA-256 of each file. Fail → delete, retry, rules-only.
3. Warm-up inference on a bundled real captured screen; record load time locally (not sent).
4. Update: new manifest version → download in background → verify → swap at next session start.
5. Rollback: manifest lists `minVersion`; kill-switch flag in manifest disables the model (rules-only).

## 8. Platform notes

- Android: llama.cpp built with NDK (arm64-v8a), CPU first; GPU/NPU backends (Vulkan/OpenCL) tried in SP1
  only if CPU misses budgets.
- iOS (later): same GGUF files and grammars; Metal backend. Same manifest.

## Not decided here (owned elsewhere)

Model choice → ADR-007 (SP1). Fine-tuning → training.md. Thresholds → brain data files only (Invariant 1).
