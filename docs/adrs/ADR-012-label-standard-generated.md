# ADR-012: The label standard is generated from the brain's data files

## Status
Proposed (2026-10-07). Needs Ashkan's acceptance. Publication of anything under `standard/` is a separate
decision (amendment-001 R16) and is not granted by this ADR.

## Context
`docs/strategy/amendment-001-data-platform.md` §3 (Program B) asks for an open label standard: category
definitions, age bands and action levels for labeling one screen or message for children 4–7 and 8–12, plus a
JSON schema for label records. Today those definitions live only in `brain-lab/data/taxonomy.yaml`, compiled
by `scripts/gen_brain.py` into the Kotlin brain. CLAUDE.md Invariant 1 and S-05 §1 forbid a second home for
categories, thresholds or actions. A hand-written `standard/taxonomy-v1.json` would be exactly that second home
and would drift from the brain.

## Decision
1. **One home, two projections.** `brain-lab/data/taxonomy.yaml` and `brain-lab/data/policy.version` remain
   the only source. `scripts/gen_standard.py` reads them through `orbo_brain.policy.load()` (the brain's own
   validation) and writes `standard/taxonomy-v1.json`. The file is never edited by hand; its first key is a
   generated-file marker. `--check` mode fails when the committed file is stale, like `gen_brain.py --check`.
2. **Parity gate in the existing test run.** `brain-lab/tests/test_standard_taxonomy.py` regenerates the
   document in memory and asserts equality with the committed file, and asserts category ids and order,
   actions, thresholds, `taxonomy_version` and `source.digest` equal the `Policy` object. It runs inside the
   `python -m pytest -q` step already in `.github/workflows/brain.yml` and `standards.yml`; no workflow change.
3. **JSON shape (schema_version 1.0.0).** Top-level keys: `$comment`, `standard` (working name, R17),
   `schema_version`, `taxonomy_version` (= `policy.version`), `source` {`file`, `digest`},
   `age_bands[]` {`id`, `ages`, `label`}, `actions[]` {`id`, `description`} in increasing severity,
   `categories[]` {`id`, `covers`, `action` per band, `threshold_bp` per band} in taxonomy order, which is the
   engine's tie-break order (`docs/contracts/brain-algorithm.md` §5). Object keys are sorted, arrays carry
   semantic order, 2-space indent, trailing newline, so the output is byte-deterministic.
4. **Open vs private.** Open (after R16): the taxonomy file, the label schema, a labeling guide and worked
   examples on public, non-harmful screens. Private, never under `standard/`: rule patterns and lexicons
   (`lexicons/rules.yaml`), Orbo lines, the labeled real-screen dataset, labelers and rubrics, trained models,
   the benchmark item bank. `standard/` therefore contains no kid data and no detection logic (S-05 §1, §3).
5. **Versioning.** `schema_version` is semver for the JSON shape; a breaking shape change is a new file
   (`taxonomy-v2.json`) with `v1` kept. `taxonomy_version` is the policy version. Category ids change only with
   a migration entry in `standard/CHANGELOG.md` mapping old to new ids. The generator creates `CHANGELOG.md`
   once as a stub and never rewrites it; entries are written by people in the PR that changes the policy.
6. **Scope.** `standard/label-schema-v1.json` (the label record format, being written on another branch) is
   covered by this ADR under the same rules: open, versioned by semver, category and action ids drawn only from
   `taxonomy-v1.json`, and a test that its enumerations equal the generated taxonomy.

## Consequences
Easier: the standard can never disagree with the brain; a policy change is one YAML edit plus two generators
and the eval, and CI catches a forgotten regeneration (test + `--check`). Adopters get stable ids and a
machine-readable file. Harder: the standard cannot say anything the brain's data does not say; descriptive
text for adopters (`covers`, action descriptions) is now policy data and gets the same review as a threshold.
`source.digest` covers all policy data files, so it changes when lexicons or lines change even if the taxonomy
does not; that is accepted (it identifies the exact policy build) and `taxonomy_version` is the stable handle.
A `.json` over 100 lines needs the checker's justification, carried in `$comment`.

## Alternatives Considered
- Hand-written `standard/taxonomy-v1.json` with a review rule: a second home for policy; violates Invariant 1.
- Make the JSON the source and generate `taxonomy.yaml` from it: inverts the brain's established pipeline
  (`gen_brain.py`, golden fixtures, Kotlin parity) for no gain, and moves policy editing out of `brain-lab/data`.
- Publish `taxonomy.yaml` itself: it carries internal comments and the brain's file layout, and YAML is a
  weaker interchange format for adopters than JSON with a schema.
- A cross-reference test only, without a generator: adopters would still receive a hand-maintained file.
