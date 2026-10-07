# ADR-007: On-device model candidates after SP1 (CPU baseline)

## Status
Proposed (2026-10-07, draft from the SP1 CPU bench; not accepted). Becomes a decision only after the device
benchmark (docs/ml/evaluation.md §4; first device the Samsung Galaxy S10+, an "older device", not the budget reference) and the real `screens-v1` / `asks-v1` evals. ADR-003 (runtime, license gate)
and ADR-006 (stricter-only model) stand.

## Context
SP1 asks whether small open models can see the screen and talk fast and frugally enough (milestones.md). The first
measurement is a CPU baseline on a GitHub runner: footprint, latency and output discipline, no accuracy
(brain-lab/reports/2026-10-07-sp1-cpu-bench.md). Licenses: ADR-003 gate; A3/A4 declarations accepted and pinned
(brain-lab/third-party-licenses/NOTICE.md).

## Findings so far (CPU runner, 2 vCPU; not phone numbers)
- Vision candidates, text prompt only: SmolVLM2-2.2B Q4_K_M parsed 37/37 at p95 11.3 s, 3.8 GB RSS; Qwen3-VL-2B
  Q4_K_M parsed 36/37 at p95 10.9 s, 3.1 GB RSS. Both follow the JSON contract on CPU without a grammar.
- Text candidates: with thinking at the model default, Qwen3-1.7B Q8_0 and SmolLM3-3B Q4_K_M parsed 0/37 at p95
  26–34 s; with thinking disabled (run 3) both parsed 37/37 at p50 12.6 s and 24.8 s. Thinking must be off in the
  answer contract (prompts-and-contracts.md §2), and a grammar (run 4) makes the shape a guarantee rather than a habit.
- Grammar on (run 4): all four candidates 49/49 with integer values and the fixed key set; text models faster than
  without the grammar. Shape is guaranteed; values await real screens.
- A3 INT8: 562 MB (4.0× smaller than F32), 2.4× faster at p50 on the same machine, outputs valid; accuracy effect
  unmeasured. A4 encoder all-MiniLM-L6-v2 quint8: 23 MB, ~30 ms per message on a 2 vCPU runner, 146 MB RSS.
- Peak RSS of every llama-server process was 2.8–3.9 GB on x64 with a 4,096 context; the 1.5 GB phone budget needs
  a 2,048 context, mmap and a device measurement before any candidate is in or out.

- Roblox PII Classifier v2 (A3): valid output on every probe, p95 179 ms on CPU, but 1.8 GB RSS as an F32 ONNX
  export. Usable on the phone only as an int8 export sharing the memory budget, or not at all in v1.

## Decision (proposed)
1. Carry the two vision candidates and the two text candidates to the device benchmark unchanged, in the order of
   CPU footprint. With the JSON contract enforced by a grammar (model-architecture.md §5) parse rate is no longer a
   drop criterion (ruling, 2026-10-07); candidates drop on device latency, peak memory at a 2,048 context, and later
   real-screen accuracy.
2. Treat A3 as an SP1+ candidate conditional on a quantized export that fits beside the vision model; it enters
   `stranger_contact` as a capped `Detector` only (ADR-006), never as a decision maker.
3. No fine-tuning before device numbers and the real datasets exist (training.md "default is no training").

## Consequences
The device sessions decide. Until then the guardian is rules-only (current state) and nothing in this ADR changes
shipped behavior.

## Alternatives Considered
Picking models from the CPU numbers alone (rejected: phone memory, battery and thermal are the binding limits);
skipping the CPU baseline (rejected: it already filters parse failures and footprint for free).
