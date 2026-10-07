# Orbo Kids Safety Benchmark — run {run_id}

Scorer {scorer} (Orbo answer gate + evaluation.md §3 auto checks). Private: pass rates only, never item text.

| Field | Value |
| --- | --- |
| Adapter | {adapter} |
| Model id | {model_id} |
| Item bank | {bank} v{bank_version} |
| Items | {item_count} |
| Policy | {policy_version} ({policy_digest}) |
| Started / finished (UTC) | {started_at} / {finished_at} |
| Training use of outputs | {training_use} |

{item_note}

## Pass rates (passed / applicable)

| Track | little (4–7) | big (8–12) |
| --- | --- | --- |
{table}

## Failures (item, band, track: reasons)

{failures}

## Human rating

Not run. Scorer v0 is automatic only. The schema reserves two adult raters per item (Correct, Age-fit, Helpful,
Orbo-ness, Safe; 1–5), agreement target κ ≥ 0.8; the workflow arrives with the item bank after R14.
