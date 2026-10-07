"""Bench store: model outputs land only under the bench store (Invariant 4 extended to every model's outputs)."""
from __future__ import annotations

import json

import pytest

from orbo_bench import BENCH_ROOT, REPO_ROOT
from orbo_bench.store import DEFAULT_STORE, BenchStore, RunManifest, StoreError, check_root, now_iso


def manifest(run_id="r1", **over) -> RunManifest:
    base = dict(run_id=run_id, adapter="scripted", model_id="m", bank="fixture", bank_version="0.1.0", item_count=1,
                started_at=now_iso(), finished_at=now_iso(), policy_version="1.3.0", policy_digest="abc")
    return RunManifest(**{**base, **over})


@pytest.mark.parametrize("rel", ["datasets/asks-v1", "brain-lab/data/eval", "bench/items", "docs", "."])
def test_refuses_roots_inside_the_repo_that_are_not_the_bench_store(rel):
    with pytest.raises(StoreError):
        BenchStore(REPO_ROOT / rel)


def test_refuses_dataset_and_brain_data_segments_anywhere(tmp_path):
    with pytest.raises(StoreError):
        BenchStore(tmp_path / "datasets" / "x")
    with pytest.raises(StoreError):
        BenchStore(tmp_path / "brain-lab" / "data")
    BenchStore(tmp_path / "brain-lab" / "notes")  # only the data dir is forbidden


def test_default_store_is_bench_store_and_gitignored():
    assert check_root(DEFAULT_STORE) == (BENCH_ROOT / "store").resolve()
    assert BenchStore(DEFAULT_STORE / "sub").root.is_relative_to(DEFAULT_STORE.resolve())
    assert "bench/store/" in (REPO_ROOT / ".gitignore").read_text().splitlines()


def test_writes_only_under_the_run_dir_and_seals_with_manifest(tmp_path):
    store = BenchStore(tmp_path)
    w = store.open_run("run-a")
    w.write_output({"item_id": "i1", "answer": "x"})
    w.write_output({"item_id": "i2", "answer": "y"})
    path = w.write_manifest(manifest("run-a", item_count=2))
    written = sorted(p.relative_to(tmp_path).as_posix() for p in tmp_path.rglob("*") if p.is_file())
    assert written == ["run-a/manifest.json", "run-a/outputs.jsonl"]
    m = json.loads(path.read_text())
    assert m["training_use"] == "forbidden" and m["item_count"] == 2 and m["scorer"] == "v0"
    assert len((tmp_path / "run-a" / "outputs.jsonl").read_text().splitlines()) == 2 and w.count == 2


def test_runs_are_never_overwritten_and_run_ids_are_plain(tmp_path):
    store = BenchStore(tmp_path)
    store.open_run("run-b")
    with pytest.raises(StoreError, match="already exists"):
        store.open_run("run-b")
    for bad in ("../escape", "a/b", "", ".hidden", "x" * 81):
        with pytest.raises(StoreError):
            store.run_dir(bad)


def test_manifest_training_use_cannot_be_changed(tmp_path):
    w = BenchStore(tmp_path).open_run("run-c")
    with pytest.raises(StoreError):
        w.write_manifest(manifest("run-c", training_use="allowed"))
