"""Validates a labeled items.jsonl against standard/label-schema-v1.json (docs/ml/data-pipeline.md §1, §4).

  python3 tools/check_items.py datasets/screens-v1/1/items.jsonl [more.jsonl ...]

Prints one line per item and exits 1 if any item is invalid. The schema admits only real sources (capture,
licensed-dataset, public-corpus), so generated, templated or model-written items are rejected by construction
(Invariant 4, real-data rule). Cross-field checks the schema cannot express are done here.
Data handled: adult-captured or licensed items only; nothing is stored or sent (S-05 §3).
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[2]
SCHEMA = ROOT / "standard/label-schema-v1.json"


def load_validator(schema_path: Path = SCHEMA) -> Draft202012Validator:
    schema = json.loads(schema_path.read_text())
    Draft202012Validator.check_schema(schema)
    return Draft202012Validator(schema)


def cross_checks(item: dict) -> list[str]:
    """Consistency rules between fields (jsonschema 2020-12 has no cross-field equality)."""
    problems = []
    labels, ids, agreement = item.get("labels_raw", []), item.get("labeler_ids", []), item.get("agreement", {})
    if isinstance(labels, list) and isinstance(ids, list) and len(labels) != len(ids):
        problems.append(f"labels_raw has {len(labels)} entries but labeler_ids has {len(ids)}")
    if isinstance(agreement, dict) and isinstance(ids, list) and agreement.get("n_labelers") != len(ids):
        problems.append(f"agreement.n_labelers={agreement.get('n_labelers')} but {len(ids)} labeler_ids")
    if isinstance(agreement, dict) and isinstance(labels, list) and labels and "agree" in agreement:
        if agreement["agree"] != (len(set(labels)) == 1):
            problems.append("agreement.agree does not match labels_raw")
    if item.get("label") == "none" and item.get("action_expected") not in (None, "allow"):
        problems.append("label none requires action_expected allow")
    return problems


def check_item(validator: Draft202012Validator, item: object) -> list[str]:
    errors = [f"{'/'.join(str(p) for p in e.absolute_path) or '<root>'}: {e.message}"
              for e in sorted(validator.iter_errors(item), key=lambda e: list(e.absolute_path))]
    if isinstance(item, dict) and isinstance(item.get("source"), str):
        errors.append("source: raw capture string form; convert to the source object at labeling time")
    if isinstance(item, dict):
        errors.extend(cross_checks(item))
    return errors


def check_file(path: Path, validator: Draft202012Validator) -> tuple[int, int]:
    """Returns (valid, invalid) counts and prints one report line per item."""
    valid = invalid = 0
    for n, raw in enumerate(path.read_text().splitlines(), start=1):
        if not raw.strip():
            continue
        try:
            item = json.loads(raw)
        except json.JSONDecodeError as e:
            invalid += 1
            print(f"{path}:{n}: INVALID not JSON: {e.msg}")
            continue
        errors = check_item(validator, item)
        label = item.get("id", "?") if isinstance(item, dict) else "?"
        if errors:
            invalid += 1
            print(f"{path}:{n}: INVALID {label}: " + "; ".join(errors))
        else:
            valid += 1
            print(f"{path}:{n}: ok {label}")
    return valid, invalid


def main(argv: list[str]) -> int:
    if not argv:
        print(__doc__)
        return 2
    validator = load_validator()
    total_valid = total_invalid = 0
    for arg in argv:
        v, i = check_file(Path(arg), validator)
        total_valid, total_invalid = total_valid + v, total_invalid + i
    print(f"check_items: {total_valid} valid, {total_invalid} invalid ({SCHEMA.relative_to(ROOT)})")
    return 1 if total_invalid else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
