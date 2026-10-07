"""Self-tests for scripts/check_workflows.py."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import check_workflows as cw  # noqa: E402


def _wf(tmp_path: Path, run: str) -> Path:
    p = tmp_path / "w.yml"
    p.write_text("name: w\non: push\njobs:\n  j:\n    runs-on: ubuntu-latest\n    steps:\n      - name: s\n        run: |\n" + "".join(f"          {l}\n" for l in run.splitlines()))
    return p


def test_single_simple_command_needs_no_guard(tmp_path):
    assert cw.violations(_wf(tmp_path, "python3 scripts/check_standards.py")) == []


def test_chain_without_guard_fails(tmp_path):
    assert len(cw.violations(_wf(tmp_path, "pip install pytest && python -m pytest -q"))) == 1


def test_multiline_without_guard_fails_and_with_guard_passes(tmp_path):
    assert len(cw.violations(_wf(tmp_path, "echo a\necho b"))) == 1
    assert cw.violations(_wf(tmp_path, "set -euo pipefail\necho a | tee x\necho b")) == []


def test_repo_workflows_are_clean():
    problems = [v for p in sorted((cw.ROOT / ".github/workflows").glob("*.yml")) for v in cw.violations(p)]
    assert problems == [], "\n".join(problems)
