# Local (On-Device) Engines — Status

**Short answer: candidates are picked and their licenses verified; none is chosen, downloaded, built into the
app or benchmarked yet.** Choosing happens in Spike 1 on the Pixel 11 Pro XL. Nothing on-device runs today
except the deterministic brain (rules), which is built and tested.

Full ML architecture, data, training, personalization and eval: [docs/ml/](../ml/README.md).
Speech: whisper.cpp (STT) and Kokoro-82M (TTS) are candidates; licenses not yet verified from license text.

## Runtime

| Piece | Choice | License | Status |
| --- | --- | --- | --- |
| Inference runtime | llama.cpp (GGUF; Android NDK, iOS Metal) | MIT | Chosen (ADR-003); not yet integrated |

## Candidate models (license verified 2026-10-06)

| Job | Candidate | Size | License | Source |
| --- | --- | --- | --- | --- |
| See the screen (vision) | Qwen3-VL 2B Instruct | 2B | Apache 2.0 | [model card](https://huggingface.co/Qwen/Qwen3-VL-2B-Instruct) |
| See the screen (vision) | SmolVLM2 2.2B Instruct | 2.2B | Apache 2.0 | [Roboflow](https://playground.roboflow.com/models/hugging-face/smolvlm2) |
| Talk to the kid (text) | Qwen3 1.7B or 4B | 1.7B / 4B | Apache 2.0 | [Simon Willison on Qwen 3](https://simonwillison.net/2025/Apr/29/qwen-3/) |
| Talk to the kid (text) | SmolLM3 3B | 3B | Apache 2.0 | [EU Open Source AI Index](https://osai-index.eu/model/smollm) |

| Asking for / sharing personal info (text) | Roblox PII Classifier (A3) | 0.6B (XLM-RoBERTa-Large fine-tune) | Declared `license: apache-2.0` in the model card metadata; **no LICENSE file in the repo** (HTTP 404 on `raw/main/LICENSE`, checked 2026-10-06). Base model FacebookAI/xlm-roberta-large declares `license: mit` in its card metadata (no LICENSE file either, checked 2026-10-06) | [model card](https://huggingface.co/Roblox/roblox-pii-classifier) |
| Slow grooming over a conversation (text) | Roblox Sentinel (A4) | library + sentence-transformer (README uses all-MiniLM-L6-v2) | Apache License 2.0, full text in `LICENSE` (sha256 c71d239d…, read 2026-10-06); the embedding model's own license is not yet read | [repo](https://github.com/Roblox/Sentinel) |

A3/A4 are SP1 benchmark entries, not v1 commitments: each becomes a `Detector` that adds evidence into
`stranger_contact`, capped by `model_cap_bp`, and ships only with a model card and an eval report. Before any use,
get the PII classifier's license as a file (ask Roblox or treat the metadata declaration as insufficient) and read the
license of its base model and of Sentinel's embedding model. A4 needs real conversation sets (ruling R12) and a
RAM-only rolling window with a test that nothing from it reaches disk or logs.

Not candidates: Gemma family (license terms need separate review), anything non-commercial.

## What "built" will mean (Spike 1 exit criteria)

1. GGUF quantized (Q4) build of each candidate runs on the Pixel 11 Pro XL through llama.cpp.
2. Measured: memory, latency per screen / per answer, battery per hour (nfr.md budgets).
3. Eval: vision candidates on the screen set as a stricter-only detector; text candidates on the Ask set through
   the answer gate.
4. ADR-007 names the winners, with the license text attached.

## How we'll run it (no new accounts needed)

- **CI baseline:** `.github/workflows/model-bench.yml` (manual) downloads GGUFs on GitHub's runners and runs the
  eval on CPU. Needs the repo pushed.
- **On the phone:** a small debug app (or Termux + llama.cpp for a first look) on the Pixel over USB.

## Why it isn't built yet
This workspace can't download models from Hugging Face (blocked), and pushing to GitHub needs your one-tap
approval for GitHub Desktop on your Mac. Both runs are queued for the morning.
