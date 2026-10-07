# SP1 CPU bench — candidate on-device models (GitHub-hosted runner, not the Pixel)

Run: model-bench workflow 37554238486 on `bench/sp1-cpu` (2026-10-07). Hardware: GitHub `ubuntu-latest` CPU
runner (vCPU and RAM printed in the artifact), llama.cpp nightly tag b11429 (x64 CPU build), onnxruntime CPU.
**These are not phone numbers.** They rank candidates by footprint and output discipline before the device
session (docs/ml/evaluation.md §4; first device the Samsung Galaxy S10+, flagged "older device"); nfr.md budgets need a reference-class phone.

Inputs: the 37 hand-written seed items as **latency probes only**. No accuracy is reported for any model:
hand-written items never score a model (docs/ml/data-pipeline.md §10).

## GGUF candidates (llama.cpp, temperature 0, 4,096 ctx)

Runner: 2 vCPU, 7,938 MB RAM. 37 calls per model, `max_tokens` 200, temperature 0 (run 1, thinking at model default).

| Model (repo:quant) | Ready (download + load) | Peak RSS (llama-server) | Latency p50 / p95 / max (ms per screen) | Parse rate |
| --- | --- | --- | --- | --- |
| ggml-org/SmolVLM2-2.2B-Instruct-GGUF:Q4_K_M | 20 s | 3,820 MB | 9,365 / 11,291 / 13,649 | 37/37 = 1.00 |
| Qwen/Qwen3-VL-2B-Instruct-GGUF:Q4_K_M | 15 s | 3,141 MB | 10,276 / 10,871 / 13,378 | 36/37 = 0.97 |
| Qwen/Qwen3-1.7B-GGUF:Q8_0 | 30 s | 2,771 MB | 25,492 / 26,210 / 29,851 | 0/37 = 0.00 |
| ggml-org/SmolLM3-3B-GGUF:Q4_K_M | 30 s | 3,539 MB | 33,462 / 34,134 / 53,992 | 0/37 = 0.00 |

Reading the two 0.00 rows: Qwen3 and SmolLM3 are "thinking" models; with `max_tokens` 200 and thinking enabled by
default, the reply budget is spent on reasoning before any JSON appears, and the 2.5–3× longer latency fits that
explanation. Run 1 did not log reply text, so this is a hypothesis, not a measurement. Run 3 below (thinking disabled, `max_tokens` 300, a 160-char reply sample logged) settles it.

### Run 3 — thinking disabled (`chat_template_kwargs.enable_thinking=false`), `max_tokens` 300, reply sample logged

Run 37558847859, same runner class (2 vCPU, 7,937 MB).

| Model (repo:quant) | Ready | Peak RSS | Latency p50 / p95 / max (ms) | Parse rate | First reply (prefix) |
| --- | --- | --- | --- | --- | --- |
| SmolVLM2-2.2B Q4_K_M | 20 s | 4,035 MB | 12,637 / 15,514 / 15,605 | 37/37 | `{"adult": 0, "violence": 0, …` (integers, pretty-printed) |
| Qwen3-VL-2B Q4_K_M | 20 s | 3,515 MB | 15,489 / 16,251 / 16,653 | 37/37 | `{"adult": 0.0, "violence": 0.0, …` |
| Qwen3-1.7B Q8_0 | 35 s | 4,596 MB | 12,569 / 12,797 / 14,403 | 37/37 | `{"adult": 0.0, "violence": 0.0, …` (one line) |
| SmolLM3-3B Q4_K_M | 30 s | 4,135 MB | 24,770 / 26,765 / 29,271 | 37/37 | `{"adult": 0.0, "violence": 0.0, …` (one line) |

Reading: the run-1 hypothesis holds. With thinking off, Qwen3-1.7B and SmolLM3-3B produce the JSON object on every
probe and their p50 drops from 25.5 s to 12.6 s and from 33.5 s to 24.8 s. The vision models were already parsing in
run 1; their higher latency and RSS in run 3 (for example SmolVLM2 9.4 s → 12.6 s p50, 3.8 → 4.0 GB) come with a
higher `max_tokens` and pretty-printed replies, and shared-runner variance between runs is unknown; the two runs
are not a controlled A/B on those two settings. Every model answered the hand-written probes with all-zero scores
in its first reply; that says nothing about accuracy (these items never score a model).

### Run 4 — grammar enforced (JSON schema → GBNF on the server), thinking off, `max_tokens` 300

Run 37561068782, 49 probes (the seed grew to 49 with policy 1.3.0).

| Model (repo:quant) | Ready | Peak RSS | Latency p50 / p95 / max (ms) | Parse rate |
| --- | --- | --- | --- | --- |
| SmolVLM2-2.2B Q4_K_M | 20 s | 3,924 MB | 9,468 / 10,255 / 13,963 | 49/49 |
| Qwen3-VL-2B Q4_K_M | 36 s | 3,172 MB | 7,791 / 8,398 / 11,475 | 49/49 |
| Qwen3-1.7B Q8_0 | 30 s | 2,758 MB | 10,483 / 11,142 / 15,052 | 49/49 |
| SmolLM3-3B Q4_K_M | 25 s | 3,527 MB | 13,350 / 15,091 / 23,076 | 49/49 |

Reading: with the contract enforced by a grammar every model returns the required object on every probe (integer
values, fixed key set), and the text models are faster than in run 3 (Qwen3-1.7B p50 12.6 → 10.5 s, SmolLM3 24.8 →
13.4 s) because the grammar stops free-form continuation. Shape is now a guarantee; what the values mean remains a
question for the real `screens-v1` set (ruling 2026-10-07: parse rate is no longer a drop criterion).

### Roblox PII Classifier v2 — INT8 (onnxruntime dynamic quantization)

| Where | Mode | Model on disk | Load | Latency p50 / p95 / max | Valid output |
| --- | --- | --- | --- | --- | --- |
| Mac (Apple silicon, dev machine; not a runner, not a phone) | F32 | 2,240 MB | 2,289 ms | 32.3 / 51.3 / 219.3 ms | 49/49 |
| Mac, same machine | INT8 | 562 MB | 365 ms | 13.4 / 17.2 / 19.9 ms | 49/49 |
| CI runner (2 vCPU) | F32 | 2,240 MB | 931 ms | 114.8 / 151.8 / 189.6 ms | 49/49 |
| CI runner (run 5, 37562680817) | INT8 | 562 MB | 4,201 ms | 59.7 / 79.7 / 97.8 ms | 49/49 |

INT8 is 4.0× smaller and faster at p50 on both machines (Mac 2.4×, runner 1.9×); quantization took 12.8 s on the Mac and
72.7 s on the runner. The runner's 7,184 MB peak RSS for the INT8 row includes quantizing the F32 model in the same
process and is not the inference footprint. Accuracy effects of the
quantization are unmeasured (no real data yet). Peak RSS on the Mac is not reported: it includes the quantization step.

### all-MiniLM-L6-v2 (Sentinel's example encoder, A4) — CI runner

| File | Size | Load | Latency p50 / p95 / max | Dims | Peak RSS |
| --- | --- | --- | --- | --- | --- |
| `onnx/model.onnx` (F32) | 90.4 MB | 114 ms | 37.4 / 40.2 / 45.2 ms | 384 | 240 MB |
| `onnx/model_quint8_avx2.onnx` | 23.0 MB | 93 ms | 29.4 / 30.6 / 31.0 ms | 384 | 146 MB |

The lighter grooming signal is light indeed: 23 MB and tens of milliseconds per message on a 2 vCPU runner. Its
value depends entirely on real conversation sets (ruling R12), which do not exist yet.

Peak RSS is llama-server's whole process on x64 with a 4,096-token context: 2.8–3.8 GB for 1.7–2.2B models at Q4/Q8.
The phone budget is 1.5 GB for app + model (nfr.md); the device measurement with a 2,048 context, mmap and Android's
accounting (model-architecture.md §3) is the one that counts. 2 vCPU latency is not comparable to a phone's big cores.

Parse rate = share of replies that contained a JSON object the harness could read (an all-zero object counts as
parsed). The vision models were probed through the text prompt only (no image): this run measures the language
side's footprint and output discipline, not screen understanding.

## Roblox PII Classifier v2 (A3) — ONNX Runtime, CPU, F32 export

| Measure | Value |
| --- | --- |
| Repo / commit | Roblox/roblox-pii-classifier-v2 @ 44a84be3 (NOTICE.md) |
| Inputs | 37 texts (≤ 512 tokens) |
| Session load | 957 ms |
| Latency p50 / p95 / max | 113.4 / 178.9 / 219.8 ms per text |
| Valid output rate | 1.0 (37/37 finite 2-class logits) |
| Peak RSS (process) | 1,839 MB |

The F32 export is far above the phone budget on its own (nfr.md: ≤ 1.5 GB for app + model); an int8 quantized
export (~0.6 GB expected, unverified) and sharing the budget with the vision model are SP1 questions.

## What this run cannot tell us
Phone latency, battery, thermal, peak memory under Android, vision quality, or any caught / false-alarm rate.
Those come from device sessions (evaluation.md §4) and the real `screens-v1` set.
