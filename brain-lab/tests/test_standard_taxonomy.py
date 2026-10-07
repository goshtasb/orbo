"""standard/taxonomy-v1.json is generated from the One Home (Invariant 1). A stale or hand-edited artifact fails
here, inside the `python -m pytest -q` run CI already executes in brain-lab (brain.yml, standards.yml)."""
from __future__ import annotations

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "scripts"))

import gen_standard as gs  # noqa: E402
from orbo_brain.policy import ACTIONS, BANDS, DATA, digest, load  # noqa: E402

DOC = json.loads(gs.OUT.read_text())
POLICY = load()


def test_committed_artifact_equals_in_memory_regeneration():
    assert gs.OUT.read_text() == gs.render(gs.build()), "standard/taxonomy-v1.json is stale: run scripts/gen_standard.py"
    assert gs.CHANGELOG.exists()


def test_category_ids_and_order_match_policy():
    assert [c["id"] for c in DOC["categories"]] == list(POLICY.categories)


def test_actions_and_thresholds_match_policy():
    for c in DOC["categories"]:
        assert c["action"] == POLICY.action[c["id"]]
        assert c["threshold_bp"] == POLICY.threshold[c["id"]]
        assert set(c["action"]) == set(c["threshold_bp"]) == set(BANDS)
        assert isinstance(c["covers"], str) and c["covers"]


def test_versions_source_and_digest():
    assert DOC["taxonomy_version"] == POLICY.version == (DATA / "policy.version").read_text().strip()
    assert DOC["source"] == {"file": gs.SOURCE_FILE, "digest": digest()} and DOC["source"]["digest"] == POLICY.digest
    assert DOC["schema_version"] == gs.SCHEMA_VERSION == "1.0.0"
    assert DOC["standard"] == gs.STANDARD_NAME


def test_age_bands_and_actions_are_complete_and_ordered():
    assert [b["id"] for b in DOC["age_bands"]] == list(BANDS)
    assert all(b["ages"] and b["label"] for b in DOC["age_bands"])
    assert [a["id"] for a in DOC["actions"]] == list(ACTIONS)  # increasing severity
    assert all(a["description"] for a in DOC["actions"])
    assert {c["action"][b] for c in DOC["categories"] for b in BANDS} <= set(ACTIONS)


def test_render_is_deterministic_and_well_formed():
    text = gs.render(gs.build())
    assert text == gs.render(gs.build()) and text.endswith("\n") and "\t" not in text
    assert json.loads(text) == DOC
    assert text.splitlines()[1].lstrip().startswith('"$comment": "over-200:')  # S-02 §3 justification for the checker
