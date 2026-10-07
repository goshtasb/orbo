# Orbo Child Safety Label Standard (working name, R17)

Status: **internal draft. Nothing in this directory is published before Ashkan's ruling R16**
(`docs/strategy/amendment-001-data-platform.md` §7). Decision record: `docs/adrs/ADR-012-label-standard-generated.md`.

## What it is

A specification for labeling one screen or one message for children in two age bands (4–7, 8–12): which
safety category it falls in and what action a guardian should take for each band. It is the open part of
Program B in amendment-001 §3. The split is:

| Open (intended license: CC BY 4.0, after R16) | Private (licensed, never published) |
| --- | --- |
| Category definitions, age bands, action levels (`taxonomy-v1.json`) | Labeled real-screen dataset |
| Label schema (`label-schema-v1.json`, separate branch) | Trained labelers, rubrics, labeling tool |
| Labeling guide and worked examples on public, non-harmful screens (not yet written) | Models trained on the data |
| | Benchmark item bank (Program A) |

Nothing in `standard/` contains kid data, screen captures, rule patterns, lexicons or Orbo lines (S-05 §1, §3).

## Files

| File | Written by | Role |
| --- | --- | --- |
| `taxonomy-v1.json` | `scripts/gen_standard.py` | The taxonomy: age bands, actions, categories with action and threshold per band |
| `CHANGELOG.md` | people, per policy version | History; the generator creates the stub once and never rewrites it |
| `README.md` | people | This file |

## How `taxonomy-v1.json` is generated

The brain's data files are the only home for safety policy (CLAUDE.md Invariant 1, S-05 §1). The standard is
a projection of them, never a second copy:

```
brain-lab/data/taxonomy.yaml + policy.version ─▶ scripts/gen_standard.py ─▶ standard/taxonomy-v1.json
```

- `python3 scripts/gen_standard.py` loads the policy through `orbo_brain.policy.load()` (so the same validation
  the brain applies runs first) and writes the JSON deterministically: sorted object keys, 2-space indent,
  trailing newline. Arrays keep semantic order: `categories` in taxonomy order, which is the decision engine's
  tie-break order (`docs/contracts/brain-algorithm.md` §5); `actions` in increasing severity.
- `python3 scripts/gen_standard.py --check` exits 1 if the committed file differs from what the data would
  produce (same convention as `scripts/gen_brain.py --check`).
- `brain-lab/tests/test_standard_taxonomy.py` regenerates the document in memory and asserts it equals the
  committed file, and that category ids, order, actions, thresholds, version and digest equal the `Policy`
  object. It runs in the existing `python -m pytest -q` step of `.github/workflows/brain.yml` and
  `standards.yml`, so a stale artifact fails CI.

### Never hand-edit

`taxonomy-v1.json` is **never edited by hand**. To change a category, band, action or threshold: edit
`brain-lab/data/taxonomy.yaml` (and bump `brain-lab/data/policy.version`), run `python3 scripts/gen_brain.py`
and `python3 scripts/gen_standard.py`, re-run the eval, and add a `CHANGELOG.md` entry. A hand edit is caught
by the test and by `--check`; the file's first key says so.

## Shape of `taxonomy-v1.json`

| Key | Meaning |
| --- | --- |
| `$comment` | Generated-file marker (also the S-02 §3 line-limit justification the checker reads) |
| `standard` | Working name (R17) |
| `schema_version` | Semver of this JSON shape; `1.0.0` today |
| `taxonomy_version` | Semver of the policy data, read from `brain-lab/data/policy.version` |
| `source.file`, `source.digest` | Source data file and `orbo_brain.policy.digest()` over all policy data files at generation time |
| `age_bands[]` | `id`, `ages`, `label`, in band order |
| `actions[]` | `id`, `description`, in increasing severity |
| `categories[]` | `id`, `covers`, `action` (per band id), `threshold_bp` (per band id, basis points 0..10000), in tie-break order |

The exact values are in the file; this README does not restate them.

## Versioning

- `schema_version` follows semver for the JSON shape: a new key is a minor bump; a renamed or removed key or a
  changed meaning is a major bump and a new file name (`taxonomy-v2.json`), with `v1` kept until adopters
  have migrated.
- `taxonomy_version` is the policy version. A threshold or action change for an existing category is a minor
  or patch bump of the policy, recorded in `CHANGELOG.md`.
- **Category ids are stable.** They are the vocabulary every detector, model, label and eval item uses
  (`taxonomy.yaml` header). An id is added, renamed, split or removed only with a migration: a `CHANGELOG.md`
  entry that maps old ids to new ones, a major `taxonomy_version` bump, and a `label-schema` migration for
  existing labels. Adopters must not invent ids outside the file.

## Adoption notes

- A label is a tuple (item, band, category id, action) using the ids in `taxonomy-v1.json`. The label record
  format is `label-schema-v1.json` (separate branch, same ADR).
- The per-band `action` is the action Orbo takes once its combined confidence for that category passes
  `threshold_bp`. An adopter with its own detector can reuse the categories, bands and actions and set its own
  confidence scale; the thresholds are Orbo's calibration, published for transparency, not a requirement.
- "Allow" is never a default: the standard describes what to do when a category is detected, and the
  surrounding system is expected to fail closed (S-05 §2).
- Worked examples use only public, non-harmful screens; the labeled real-screen dataset stays private.

## Related

- `docs/strategy/amendment-001-data-platform.md` §3 (Program B), §7 (R16, R17)
- `docs/adrs/ADR-012-label-standard-generated.md`
- `brain-lab/data/taxonomy.yaml`, `brain-lab/orbo_brain/policy.py`
