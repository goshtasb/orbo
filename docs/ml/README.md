# ML Package — On-Device Models (everything except Claude)

Status 2026-10-06: **design written, nothing trained, downloaded or benchmarked.** Depends on ADR-006
(proposed). Claude is covered elsewhere ([ADR-004](../adrs/ADR-004-claude-relay.md),
[relay-api.md](../contracts/relay-api.md), [anthropic-costs.md](../plan/anthropic-costs.md)).

## The four on-device models

| Job | Model role | Candidates | Feeds |
| --- | --- | --- | --- |
| See the screen | Vision-language model (VLM) | Qwen3-VL 2B, SmolVLM2 2.2B | `Detector` (stricter-only) + "where do I tap" help |
| Talk to the kid | Small text LLM | Qwen3 1.7B / 4B, SmolLM3 3B | `AskGate` route `local` |
| Hear the kid | Speech-to-text | whisper.cpp + Whisper tiny/base; Android on-device recognizer as baseline | Ask flow |
| Orbo's voice | Text-to-speech | Kokoro-82M; Android system TTS as baseline | Ask flow, step-in lines |

All run through one runtime family: llama.cpp / ggml (MIT). Licenses: see [engines.md](../plan/engines.md);
STT/TTS licenses are **not yet verified from license text** (SP1 task).

## Documents

| Doc | Covers |
| --- | --- |
| [model-architecture.md](./model-architecture.md) | Runtime, components, memory/battery scheduling, output contracts, brain integration |
| [prompts-and-contracts.md](./prompts-and-contracts.md) | Exact prompts, JSON schemas/grammars, parsing and failure rules |
| [data-pipeline.md](./data-pipeline.md) | Real-data-only sourcing, capture, labeling, versioning |
| [training.md](./training.md) | Fine-tuning (LoRA), compute, conversion to GGUF, quantization, release |
| [personalization.md](./personalization.md) | Per-kid adaptation from parent feedback (bounded, on device) |
| [evaluation.md](./evaluation.md) | ML evals: detector, conversation quality, benchmark protocol, red team |
| [model-card-template.md](./model-card-template.md) | Required card for every shipped model |
| [capture-tool.md](./capture-tool.md) | Debug-only dataset capture tool: redaction, refusals, export |

## Pipeline at a glance

```mermaid
flowchart LR
  subgraph lab[brain-lab / training machine — never kid data]
    real[real-app captures by adults] --> human[2 human labelers]
    pub[licensed real datasets] --> human
    human --> ds[(versioned datasets)]
    ds --> ft[LoRA fine-tune]
    base[Apache-2.0 base weights] --> ft
    ft --> conv[merge → GGUF → quantize]
    conv --> ev{eval gates}
  end
  ev -- pass --> card[model card + ADR] --> sign[sign manifest] --> cdn[(models.orbo.app)]
  cdn -- download, SHA-256 + signature --> phone
  subgraph phone[Phone]
    rt[llama.cpp runtime] --> det[Detector] --> brain[deterministic brain]
    rt --> ask[local answers] --> gate[answer gate]
  end
```

## Order of work

1. **SP1 baseline (no training):** stock quantized candidates, our prompts, eval sets → ADR-007 picks models.
2. **Data:** build `screens-v1`, `asks-v1` per [data-pipeline.md](./data-pipeline.md).
3. **Fine-tune only if SP1 misses a gate** that prompting can't fix ([training.md](./training.md)).
4. **Personalization** after the guardian ships ([personalization.md](./personalization.md)).

## Rules that bind every ML change (from CLAUDE.md, S-05)

- Real data only for training and eval; never mock or generated data. No children's data anywhere.
- Claude outputs never used to create, label or filter training data. No Gemini API.
- Models add evidence only; they can never remove a step-in or loosen a hard line.
- Every model output passes the deterministic layer before it reaches the kid.
- A model ships only with a model card, eval report and ADR.
