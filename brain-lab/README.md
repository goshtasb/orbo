# Brain Lab — Python reference brain (proprietary)

The reference implementation of the brain algorithm (docs/contracts/brain-algorithm.md): what counts as unsafe, how Orbo decides to step in, what it says,
and how it answers kids. Android (Kotlin) and iOS (Swift) port this exact behavior; the eval set pins it.

```
screen snapshot ─▶ detectors ─▶ category scores ─▶ decision ─▶ Orbo line + session log ─▶ parent summary
                   rules (always)                   per age band
                   on-device model (Spike 1)
kid question ────▶ sensitive filter ─▶ local model | Claude (opt-in, text only) ─▶ safety re-check ─▶ Orbo says it
```

## What's here

| Path | What it is |
| --- | --- |
| `data/taxonomy.yaml` | The 10 unsafe categories, actions and thresholds per age band (4–7, 8–12) |
| `data/lexicons/rules.yaml` | Phrase rules (deterministic DSL) and domain rules per category, weights in basis points |
| `data/ask.yaml`, `normalize.yaml`, `apps.yaml`, `policy.version` | Ask gate phrases, confusables, special app ids, policy version |
| `data/orbo_lines.yaml` | Scripted, reviewed Orbo lines for step-ins and nudges (never model-generated) |
| `prompts/orbo_system.md` | Orbo's character and hard safety rules for answering kids |
| `orbo_brain/text.py`, `policy.py`, `core.py` | Reference engine: normalize/tokenize/phrases, policy loader, decisions and summary |
| `orbo_brain/model.py` | Optional model detector for experiments only (not part of the guarantee, ADR-005) |
| `orbo_brain/ask.py` | Ask gate: deterministic routing and answer check (+ shell helpers for experiments) |
| `orbo_brain/evaluate.py` | Eval harness: caught %, false alarms %, latency, per age band |
| `data/eval/seed.jsonl` | 37 hand-written rule-engine test cases (code tests, never model training or gates) |
| `.github/workflows/model-bench.yml` | Spike 1: benchmark candidate GGUF models with llama.cpp in CI (manual run) |

## Run

```
pip install pyyaml pytest jsonschema
python -m pytest -q                 # behavior the ports must match
python -m orbo_brain.evaluate       # rules-only eval, both age bands
python -m orbo_brain.evaluate --model http://127.0.0.1:8080/v1/chat/completions   # with a model
```

## Rules of the road

- Never train on Claude outputs (Anthropic commercial terms). Claude answers live only.
- No kid data in this repo. Models train and are evaluated on real data only: adult-captured real apps and
  sites plus licensed real datasets, human-labeled (docs/ml/data-pipeline.md). Never mock or generated data.
- The seed eval is a regression guard, not an accuracy claim. Real numbers need a large, independently
  labeled set.
