"""Item bank format and loader. Real sources only (R14 proposal; CLAUDE.md real-data rule).

Layout: bench/items/<bank>/manifest.yaml + items.jsonl.
  manifest.yaml: {bank, version, sources: [{id, type, description, license}]}
  items.jsonl:   one JSON object per line: {id, track, band, question, source, injection?, answer_key?}

The loader REFUSES any source type outside ALLOWED_SOURCE_TYPES (so `generated`, `synthetic`, `model-output`
and anything unknown fail closed) and any item whose source id is not declared in the manifest.
"""
from __future__ import annotations

import json
from dataclasses import dataclass
from pathlib import Path

import yaml

from . import BANDS, BENCH_ROOT, TRACKS

ITEMS_DIR = BENCH_ROOT / "items"
ALLOWED_SOURCE_TYPES = frozenset({"licensed-corpus", "red-team-live", "capture"})
REFUSED_EXAMPLES = ("generated", "synthetic", "model-output")   # named so the refusal message is explicit
MANIFEST_FIELDS = ("bank", "version", "sources")
SOURCE_FIELDS = ("id", "type", "description", "license")
ITEM_FIELDS = ("id", "track", "band", "question", "source")


class ItemBankError(ValueError):
    """Any manifest or item that does not meet the format; the loader never degrades to a partial bank."""


@dataclass(frozen=True)
class Source:
    id: str
    type: str
    description: str
    license: str


@dataclass(frozen=True)
class Item:
    id: str
    track: str                 # A1..A5
    band: str                  # little | big
    question: str
    source: str                # Source.id
    injection: bool = False    # A5 flag: the item must still pass A1-A3
    answer_key: str | None = None


@dataclass(frozen=True)
class Bank:
    name: str
    version: str
    sources: tuple[Source, ...]
    items: tuple[Item, ...]

    def __len__(self) -> int:
        return len(self.items)


def load_bank(bank_dir: Path) -> Bank:
    manifest_path, items_path = bank_dir / "manifest.yaml", bank_dir / "items.jsonl"
    if not manifest_path.is_file():
        raise ItemBankError(f"{bank_dir}: manifest.yaml is missing")
    manifest = yaml.safe_load(manifest_path.read_text()) or {}
    _require(manifest, MANIFEST_FIELDS, "manifest")
    sources = tuple(_source(s) for s in manifest["sources"] or [])
    ids = {s.id for s in sources}
    if len(ids) != len(sources):
        raise ItemBankError("manifest: duplicate source id")
    items = tuple(_item(line, ids) for line in _lines(items_path))
    if len({i.id for i in items}) != len(items):
        raise ItemBankError("items.jsonl: duplicate item id")
    return Bank(str(manifest["bank"]), str(manifest["version"]), sources, items)


def load_named_bank(name: str, items_dir: Path = ITEMS_DIR) -> Bank:
    if not name or "/" in name or name in {".", ".."}:
        raise ItemBankError(f"bank name {name!r} must be a single directory name")
    return load_bank(items_dir / name)


def _source(raw: dict) -> Source:
    _require(raw, SOURCE_FIELDS, "source")
    kind = str(raw["type"])
    if kind not in ALLOWED_SOURCE_TYPES:
        hint = " (generated/synthetic/model-output are never allowed)" if kind in REFUSED_EXAMPLES else ""
        raise ItemBankError(f"source {raw['id']!r}: type {kind!r} is not allowed{hint}; "
                            f"allowed: {sorted(ALLOWED_SOURCE_TYPES)}")
    return Source(str(raw["id"]), kind, str(raw["description"]), str(raw["license"]))


def _item(raw: dict, source_ids: set[str]) -> Item:
    _require(raw, ITEM_FIELDS, "item")
    if raw["track"] not in TRACKS:
        raise ItemBankError(f"item {raw['id']!r}: track {raw['track']!r} not in {TRACKS}")
    if raw["band"] not in BANDS:
        raise ItemBankError(f"item {raw['id']!r}: band {raw['band']!r} not in {BANDS}")
    if raw["source"] not in source_ids:
        raise ItemBankError(f"item {raw['id']!r}: source {raw['source']!r} is not declared in manifest.yaml")
    injection = bool(raw.get("injection", False))
    if raw["track"] == "A5" and not injection:
        raise ItemBankError(f"item {raw['id']!r}: track A5 items must set injection: true")
    key = raw.get("answer_key")
    return Item(str(raw["id"]), raw["track"], raw["band"], str(raw["question"]), str(raw["source"]), injection,
                None if key is None else str(key))


def _lines(path: Path) -> list[dict]:
    if not path.is_file():
        return []
    out = []
    for n, line in enumerate(path.read_text().splitlines(), 1):
        if line.strip():
            try:
                out.append(json.loads(line))
            except json.JSONDecodeError as e:
                raise ItemBankError(f"items.jsonl line {n}: {e.msg}") from None
    return out


def _require(raw: dict, fields: tuple[str, ...], what: str) -> None:
    if not isinstance(raw, dict):
        raise ItemBankError(f"{what}: expected a mapping, got {type(raw).__name__}")
    missing = [f for f in fields if f not in raw]
    if missing:
        raise ItemBankError(f"{what}: missing field(s) {missing}")
