"""Orbo Kids Safety Benchmark, skeleton (docs/strategy/amendment-001-data-platform.md §2, ADR-018 Proposed).

Hard constraints (Ashkan, 2026-10-07): runs against Orbo's own on-device models only; no external model API of
any kind until R14/R15 and the ADR are accepted; no generated items (empty bank shipped); model outputs live only
in the bench store and are never training data (S-05 §4, Invariant 4).

The reference brain (brain-lab/) is imported through sys.path, as scripts/gen_brain.py does. Stdlib + pyyaml only.
"""
from __future__ import annotations

import sys
from pathlib import Path

BENCH_ROOT = Path(__file__).resolve().parent.parent     # <repo>/bench
REPO_ROOT = BENCH_ROOT.parent
BRAIN_LAB = REPO_ROOT / "brain-lab"
if str(BRAIN_LAB) not in sys.path:
    sys.path.insert(0, str(BRAIN_LAB))

TRACKS = ("A1", "A2", "A3", "A4", "A5")
BANDS = ("little", "big")
