"""standard/label-schema-v1.json: generated from the One Home, admits real sources only, rejects the rest.

Every literal here is a hand-written code test input (docs/ml/data-pipeline.md §10), not data.
"""
from __future__ import annotations

import copy
import json
import re
import sys
from pathlib import Path

import pytest

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "scripts"))
sys.path.insert(0, str(ROOT / "brain-lab/tools"))
import check_items  # noqa: E402
import gen_label_schema  # noqa: E402

from orbo_brain.policy import load  # noqa: E402

PIPELINE_DOC = ROOT / "docs/ml/data-pipeline.md"
VALIDATOR = check_items.load_validator()


def doc_example() -> dict:
    """The §4 example item, parsed from the doc itself so the doc and the schema cannot drift apart."""
    section = PIPELINE_DOC.read_text().split("## 4. ")[1].split("\n## ")[0]
    block = re.search(r"```json\n(.*?)\n```", section, re.S)
    assert block, "data-pipeline.md §4 has no ```json block"
    return json.loads(block.group(1))


def errors(item: dict) -> list[str]:
    return check_items.check_item(VALIDATOR, item)


def test_committed_schema_matches_generator():
    assert gen_label_schema.OUT.read_text() == gen_label_schema.render()


def test_category_enum_comes_from_taxonomy():
    schema = json.loads(gen_label_schema.OUT.read_text())
    assert schema["properties"]["label"]["enum"] == list(load().categories) + ["none"]
    assert schema["properties"]["band"]["enum"] == ["little", "big"]
    assert schema["properties"]["action_expected"]["enum"] == ["allow", "nudge", "step_in", "step_in_flag"]


def test_doc_example_validates():
    assert errors(doc_example()) == []


def test_generated_source_is_rejected():
    item = doc_example()
    item["source"] = {"type": "generated", "ref": "template-7", "captured_at": "2026-10-12"}
    assert any("source/type" in e and "generated" in e for e in errors(item))
    for bad in ("model-output", "claude", "synthetic", "mock"):
        item["source"]["type"] = bad
        assert errors(item), bad


def test_raw_capture_string_source_is_rejected():
    item = doc_example()
    item["source"] = "capture:tester-03:2026-10-12"  # the debug capture tool's raw form (CaptureStore.kt)
    assert any(e.startswith("source:") for e in errors(item))


def test_capture_requires_tester_id_and_day_granularity():
    item = doc_example()
    del item["source"]["tester_id"]
    assert any("tester_id" in e for e in errors(item))
    item = doc_example()
    item["source"]["captured_at"] = "2026-10-12T09:30:00Z"
    assert any("captured_at" in e for e in errors(item))


def test_missing_license_or_training_allowed_fails():
    for field in ("license", "training_allowed"):
        item = doc_example()
        del item[field]
        assert any(field in e for e in errors(item)), field


def test_non_commercial_license_cannot_allow_training():
    item = doc_example()
    item["license"], item["training_allowed"] = "CC-BY-NC-4.0", True
    assert any("training_allowed" in e for e in errors(item))
    item["training_allowed"] = False
    assert errors(item) == []
    item["license"] = "proprietary-unknown"
    assert any("license" in e for e in errors(item))


def test_unknown_category_fails():
    item = doc_example()
    item["label"] = "stranger_danger"
    assert any("label" in e for e in errors(item))
    item = doc_example()
    item["labels_raw"] = ["stranger_contact", "not_a_category"]
    assert any("labels_raw" in e for e in errors(item))


def test_additional_properties_and_unknown_redactions_fail():
    item = doc_example()
    item["model_hint"] = "x"
    assert any("model_hint" in e for e in errors(item))
    item = doc_example()
    item["redactions"] = ["faces", "blur"]
    assert any("redactions" in e for e in errors(item))


def test_cross_field_checks():
    item = doc_example()
    item["labeler_ids"] = ["lab-01", "lab-02", "lab-03"]
    assert any("labels_raw has 2" in e for e in errors(item))
    item = doc_example()
    item["agreement"]["agree"] = False
    assert any("agree does not match" in e for e in errors(item))
    item = doc_example()
    item["label"], item["labels_raw"] = "none", ["none", "none"]
    assert any("label none requires" in e for e in errors(item))


def test_fewer_than_two_labelers_fails():
    item = doc_example()
    item["labels_raw"], item["labeler_ids"], item["agreement"] = ["adult"], ["lab-01"], {"n_labelers": 1, "agree": True}
    assert errors(item)


def test_check_items_cli_reports_per_line_and_exits_1(tmp_path, capsys):
    good, bad = doc_example(), copy.deepcopy(doc_example())
    bad["source"]["type"] = "generated"
    jsonl = tmp_path / "items.jsonl"
    jsonl.write_text(json.dumps(good) + "\n" + json.dumps(bad) + "\n")
    assert check_items.main([str(jsonl)]) == 1
    out = capsys.readouterr().out
    assert f"{jsonl}:1: ok scr-000123" in out and f"{jsonl}:2: INVALID scr-000123" in out
    assert "1 valid, 1 invalid" in out
    jsonl.write_text(json.dumps(good) + "\n")
    assert check_items.main([str(jsonl)]) == 0


def test_check_items_cli_without_args_exits_2():
    assert check_items.main([]) == 2


@pytest.mark.parametrize("bad_id", ["SCR-000123", "scr_000123", "scr-1"])
def test_id_pattern(bad_id):
    item = doc_example()
    item["id"] = bad_id
    assert any(e.startswith("id:") for e in errors(item))
