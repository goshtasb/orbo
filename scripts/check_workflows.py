#!/usr/bin/env python3
"""CI hygiene gate (Ashkan, 2026-10-07): every multi-command workflow step starts with `set -euo pipefail`,
so a failing command in a pipeline or chain can never pass masked.

  python3 scripts/check_workflows.py            # exit 1 on any violation

A step is multi-command when its `run` block has more than one line or contains &&, ||, ; or |.
"""
from __future__ import annotations

import sys
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parent.parent
GUARD = "set -euo pipefail"
MULTI_TOKENS = ("&&", "||", ";", "|")


def is_multi(run: str) -> bool:
    body = run.strip()
    return "\n" in body or any(t in body for t in MULTI_TOKENS)


def violations(path: Path) -> list[str]:
    doc = yaml.safe_load(path.read_text()) or {}
    out = []
    for job_name, job in (doc.get("jobs") or {}).items():
        for i, step in enumerate(job.get("steps") or []):
            run = step.get("run")
            if not run or not is_multi(run):
                continue
            first = run.strip().splitlines()[0].strip()
            if first != GUARD:
                label = step.get("name") or f"step {i}"
                where = path.relative_to(ROOT) if path.is_relative_to(ROOT) else path.name
                out.append(f"{where}: job '{job_name}', {label}: multi-command run must start with `{GUARD}`")
    return out


def main() -> int:
    problems = [v for p in sorted((ROOT / ".github/workflows").glob("*.yml")) for v in violations(p)]
    for p in problems:
        print(p)
    print(f"workflow gate: {'FAIL' if problems else 'OK'} ({len(problems)} violation(s))")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
