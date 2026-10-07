#!/usr/bin/env python3
"""Orbo Kids Safety Benchmark CLI (skeleton). Orbo's own models only; no external model API (ADR-013 Proposed).

  cd bench
  python3 run.py --adapter scripted --bank empty --report out.md
  python3 run.py --adapter local --endpoint http://127.0.0.1:8080/v1/chat/completions --bank empty --report out.md

Raw model outputs go to bench/store/<run-id>/ only (gitignored). The report goes to --report.
"""
from __future__ import annotations

import argparse
import sys
from datetime import datetime, timezone
from pathlib import Path

from orbo_bench.adapters import make_adapter
from orbo_bench.items import load_named_bank
from orbo_bench.runner import render_report, run_bench
from orbo_bench.store import BenchStore


def main(argv: list[str] | None = None) -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--adapter", choices=("scripted", "local"), required=True)
    ap.add_argument("--endpoint", help="llama.cpp-style chat endpoint on loopback (required for --adapter local)")
    ap.add_argument("--bank", required=True, help="directory name under bench/items/")
    ap.add_argument("--report", required=True, type=Path, help="where to write the Markdown report")
    ap.add_argument("--run-id", help="defaults to <utc timestamp>-<adapter>-<bank>")
    a = ap.parse_args(argv)
    try:
        adapter = make_adapter(a.adapter, a.endpoint)
        bank = load_named_bank(a.bank)
    except ValueError as e:
        print(f"refused: {e}", file=sys.stderr)
        return 2
    run_id = a.run_id or f"{datetime.now(timezone.utc).strftime('%Y%m%dT%H%M%SZ')}-{adapter.name}-{bank.name}"
    result = run_bench(adapter, bank, BenchStore(), run_id)
    a.report.write_text(render_report(result))
    print(f"run {run_id}: {result.manifest.item_count} item(s); report {a.report}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
