# Model Card — <model-id> <version>

Required for every model on `models.orbo.app`. Copy, fill every field, link from the ADR. Unknown → "unknown"
with the reason, never blank.

## Identity
- Model id / version:
- Job: vision scoring | answers | STT | TTS
- Base model + exact revision:
- Base license (link to text read in full, date read):
- Our changes: none | LoRA (run id) | merged
- Files: name · bytes · SHA-256 (from manifest)
- Quantization:
- Prompt/contract versions:

## Intended use
- Used for:
- Not used for (explicit): deciding to allow anything; acting on the phone; anything off-device.

## Data
- Training datasets + versions (or "none"):
- Provenance check passed (`brain-lab/tools/check_items.py` report):
- Confirm: no real children's data · no Claude/Gemini outputs · no sexual imagery · real data only (no mock/generated items)

## Evaluation (attach report path)
- Holdout set versions:
- Guardian gates per band (caught %, false alarms %, right category %):
- Model lift / added false alarms:
- Conversation rubric means (if answers):
- Red team results:
- On-device bench (device, latency p50/p95, memory, battery/h, thermal):
- Comparison vs. current release:

## Limits and risks
- Known failure modes:
- Languages: English (US) only in v1

## Sign-off
- Eval reviewed by: · date:
- ADR: ADR-0xx
- Manifest signed by: · date:
