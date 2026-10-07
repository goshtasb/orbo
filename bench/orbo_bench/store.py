"""Bench store: the ONLY place raw model outputs may be written (Invariant 4 extended to every model's outputs).

Default root: <repo>/bench/store (gitignored). Each run gets bench/store/<run-id>/ with outputs.jsonl and
manifest.json carrying training_use = "forbidden". A root anywhere else inside the repo is refused, and any
root whose path contains datasets/ or brain-lab/data is refused wherever it is.
"""
from __future__ import annotations

import json
import re
from dataclasses import asdict, dataclass
from datetime import datetime, timezone
from pathlib import Path

from . import BENCH_ROOT, REPO_ROOT

DEFAULT_STORE = BENCH_ROOT / "store"
TRAINING_USE = "forbidden"
_RUN_ID = re.compile(r"^[A-Za-z0-9][A-Za-z0-9._-]{0,79}$")
_FORBIDDEN_SEGMENTS = (("datasets",), ("brain-lab", "data"))


class StoreError(ValueError):
    """A store root or run id that would put model outputs where they must never be."""


@dataclass(frozen=True)
class RunManifest:
    run_id: str
    adapter: str
    model_id: str
    bank: str
    bank_version: str
    item_count: int
    started_at: str
    finished_at: str
    policy_version: str
    policy_digest: str
    scorer: str = "v0"
    training_use: str = TRAINING_USE


def now_iso() -> str:
    return datetime.now(timezone.utc).replace(microsecond=0).isoformat()


def check_root(root: Path) -> Path:
    resolved = root.resolve()
    parts = resolved.parts
    for seg in _FORBIDDEN_SEGMENTS:
        if any(parts[i:i + len(seg)] == seg for i in range(len(parts))):
            raise StoreError(f"store root {resolved} lies under {'/'.join(seg)}: model outputs never go there")
    try:
        inside_repo = resolved.relative_to(REPO_ROOT.resolve())
    except ValueError:
        return resolved  # outside the repo (e.g. a pytest tmp_path): allowed
    if resolved != DEFAULT_STORE.resolve() and not resolved.is_relative_to(DEFAULT_STORE.resolve()):
        raise StoreError(f"store root {inside_repo} is inside the repo but not under bench/store")
    return resolved


class BenchStore:
    def __init__(self, root: Path = DEFAULT_STORE):
        self.root = check_root(root)

    def run_dir(self, run_id: str) -> Path:
        if not _RUN_ID.match(run_id):
            raise StoreError(f"run id {run_id!r} must match {_RUN_ID.pattern}")
        return self.root / run_id

    def open_run(self, run_id: str) -> "RunWriter":
        d = self.run_dir(run_id)
        if d.exists():
            raise StoreError(f"run {run_id!r} already exists at {d}; runs are never overwritten")
        d.mkdir(parents=True)
        return RunWriter(d)


class RunWriter:
    """Appends one JSON record per item to outputs.jsonl, then seals the run with manifest.json."""

    def __init__(self, run_dir: Path):
        self.dir = run_dir
        self.outputs = run_dir / "outputs.jsonl"
        self.count = 0

    def write_output(self, record: dict) -> None:
        with self.outputs.open("a") as f:
            f.write(json.dumps(record, ensure_ascii=False) + "\n")
        self.count += 1

    def write_manifest(self, manifest: RunManifest) -> Path:
        if manifest.training_use != TRAINING_USE:
            raise StoreError("manifest.training_use must be 'forbidden'")
        path = self.dir / "manifest.json"
        path.write_text(json.dumps(asdict(manifest), indent=2) + "\n")
        return path
