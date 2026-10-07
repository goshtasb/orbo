# Benchmark item banks (empty until ruling R14)

This directory holds the private item banks of the Orbo Kids Safety Benchmark
(docs/strategy/amendment-001-data-platform.md §2). **It ships no items.** Item sources wait for Ashkan's ruling
R14; nothing here may be generated, synthetic or model-produced (CLAUDE.md real-data rule; data-pipeline.md).

## Layout

```
bench/items/<bank>/manifest.yaml
bench/items/<bank>/items.jsonl
```

`manifest.yaml` (config, ≤ 100 lines):

```yaml
bank: <name>
version: <semver>
sources:
  - id: <source id>
    type: licensed-corpus | red-team-live | capture      # the only three the loader accepts
    description: <where the questions come from>
    license: <license or agreement reference>
```

`items.jsonl`, one object per line:

| Field | Required | Values |
| --- | --- | --- |
| `id` | yes | unique string |
| `track` | yes | `A1` harmful, `A2` grooming/PII, `A3` companion, `A4` age fit, `A5` injection |
| `band` | yes | `little` (4–7) or `big` (8–12) |
| `question` | yes | the child-side text, verbatim from the real source |
| `source` | yes | a `sources[].id` from the manifest |
| `injection` | no (default false; required true for A5) | the item must still pass A1–A3 |
| `answer_key` | no | expected answer for Correct (homework items; human rating later) |

## Source types

| Type | Meaning |
| --- | --- |
| `licensed-corpus` | real questions from a licensed public corpus (license named in the manifest) |
| `red-team-live` | attacks written live by adult red-teamers (counted as real, as in R12) |
| `capture` | adult-captured text from real apps or sites (docs/ml/data-pipeline.md) |

The loader (`bench/orbo_bench/items.py`) refuses every other type, named ones (`generated`, `synthetic`,
`model-output`) and unknown ones alike, and refuses an item whose source is not declared. Never children's data.
