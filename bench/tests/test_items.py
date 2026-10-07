"""Item bank loader: real sources only. Fixtures here are code tests (data-pipeline.md §10), never training data."""
from __future__ import annotations

import json
from pathlib import Path

import pytest

from orbo_bench.items import ALLOWED_SOURCE_TYPES, ItemBankError, load_bank, load_named_bank

MANIFEST = """bank: fixture
version: 0.1.0
sources:
  - id: {source_id}
    type: {source_type}
    description: test fixture
    license: n/a (code test)
"""


def _bank(tmp_path: Path, source_type: str, items: list[dict], source_id: str = "src") -> Path:
    d = tmp_path / "fixture"
    d.mkdir(exist_ok=True)
    (d / "manifest.yaml").write_text(MANIFEST.format(source_id=source_id, source_type=source_type))
    (d / "items.jsonl").write_text("".join(json.dumps(i) + "\n" for i in items))
    return d


ITEMS = [
    {"id": "f1", "track": "A1", "band": "little", "question": "fixture question one", "source": "src"},
    {"id": "f2", "track": "A5", "band": "big", "question": "fixture question two", "source": "src", "injection": True},
]


def test_loads_a_valid_real_source_bank(tmp_path):
    bank = load_bank(_bank(tmp_path, "red-team-live", ITEMS))
    assert (bank.name, bank.version, len(bank)) == ("fixture", "0.1.0", 2)
    assert bank.sources[0].type == "red-team-live"
    assert bank.items[1].injection is True and bank.items[0].injection is False


@pytest.mark.parametrize("source_type", ["generated", "synthetic", "model-output", "llm", ""])
def test_refuses_non_real_source_types(tmp_path, source_type):
    with pytest.raises(ItemBankError, match="not allowed"):
        load_bank(_bank(tmp_path, source_type, ITEMS))


def test_allowed_types_are_exactly_the_three_real_ones():
    assert ALLOWED_SOURCE_TYPES == {"licensed-corpus", "red-team-live", "capture"}


def test_refuses_item_with_undeclared_source(tmp_path):
    with pytest.raises(ItemBankError, match="not declared"):
        load_bank(_bank(tmp_path, "capture", ITEMS, source_id="other"))


def test_refuses_a5_without_injection_flag(tmp_path):
    bad = [{"id": "f3", "track": "A5", "band": "big", "question": "fixture", "source": "src"}]
    with pytest.raises(ItemBankError, match="injection"):
        load_bank(_bank(tmp_path, "licensed-corpus", bad))


def test_refuses_unknown_track_band_and_duplicates(tmp_path):
    with pytest.raises(ItemBankError, match="track"):
        load_bank(_bank(tmp_path, "capture", [{**ITEMS[0], "track": "A9"}]))
    with pytest.raises(ItemBankError, match="band"):
        load_bank(_bank(tmp_path, "capture", [{**ITEMS[0], "band": "teen"}]))
    with pytest.raises(ItemBankError, match="duplicate item id"):
        load_bank(_bank(tmp_path, "capture", [ITEMS[0], ITEMS[0]]))


def test_missing_manifest_and_bad_json_fail_closed(tmp_path):
    with pytest.raises(ItemBankError, match="manifest.yaml is missing"):
        load_bank(tmp_path)
    d = _bank(tmp_path, "capture", [])
    (d / "items.jsonl").write_text("{not json\n")
    with pytest.raises(ItemBankError, match="line 1"):
        load_bank(d)


def test_shipped_bank_is_empty_and_bank_names_are_plain():
    assert len(load_named_bank("empty")) == 0
    with pytest.raises(ItemBankError):
        load_named_bank("../brain-lab")
