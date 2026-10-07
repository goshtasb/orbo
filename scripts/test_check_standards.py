"""Self-tests for scripts/check_standards.py (ADR-011 condition: run in CI). Probe files are written under the
real feature tree and removed again, because the checker resolves Api.kt declarations from ROOT."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import check_standards as cs  # noqa: E402

FEATURES = cs.FEATURES_DIR
PROBE = FEATURES / "zzprobe"


def _write(rel: str, text: str) -> Path:
    p = FEATURES / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(text)
    return p


def _cleanup() -> None:
    import shutil
    shutil.rmtree(PROBE, ignore_errors=True)
    cs._API_CACHE.clear()


def test_api_symbol_import_is_allowed_and_internal_import_is_not():
    try:
        _write("zzprobe/Api.kt", "package com.orbo.features.zzprobe\n\ninterface ZzprobeApi\ndata class ZzRecord(val id: String)\n")
        ok = _write("zzprobe/ui/Ok.kt", "package com.orbo.features.zzprobe.ui\nimport com.orbo.features.summary.SummaryApi\nimport com.orbo.features.summary.SessionRecord\n")
        bad = _write("zzprobe/ui/Bad.kt", "package com.orbo.features.zzprobe.ui\nimport com.orbo.features.summary.data.SessionStore\n")
        cs._API_CACHE.clear()
        assert cs.check(ok) == []
        problems = cs.check(bad)
        assert len(problems) == 1 and "S-01 §2.2" in problems[0] and "'data' of feature 'summary'" in problems[0]
    finally:
        _cleanup()


def test_own_feature_internals_and_shared_are_fine():
    try:
        _write("zzprobe/Api.kt", "package com.orbo.features.zzprobe\ninterface ZzprobeApi\n")
        own = _write("zzprobe/ui/Own.kt", "package com.orbo.features.zzprobe.ui\nimport com.orbo.features.zzprobe.state.Thing\nimport com.orbo.shared.theme.OrboTheme\n")
        cs._API_CACHE.clear()
        assert cs.check(own) == []
    finally:
        _cleanup()


def test_api_symbols_are_read_from_api_kt():
    assert "SummaryApi" in cs.api_symbols("summary")
    assert "SessionRecord" in cs.api_symbols("summary")
    assert "SessionStore" not in cs.api_symbols("summary")


def test_other_rules_still_fire():
    try:
        fake_key = "sk-" + "ant-" + "abcdefghijklmnop"  # assembled so this test file itself passes the gate
        p = _write("zzprobe/ui/Secrets.kt", f"package com.orbo.features.zzprobe.ui\nval k = \"{fake_key}\"\nval x = listOf(1).first()!!\n")
        problems = cs.check(p)
        assert any("S-06 §3" in m for m in problems) and any("S-02 §5" in m for m in problems)
    finally:
        _cleanup()


def test_nested_checkouts_and_claude_dir_are_not_scanned():
    """ADR-016: an agent worktree under .claude/ or any directory with its own .git is another checkout."""
    import shutil
    nested = cs.ROOT / "zzprobe-nested"
    claude = cs.ROOT / ".claude" / "worktrees" / "zzprobe-agent"
    try:
        for root in (nested, claude):
            root.mkdir(parents=True, exist_ok=True)
            (root / "big.md").write_text("x\n" * 300)
        (nested / ".git").write_text("gitdir: elsewhere\n")
        scanned = {p.resolve() for p in cs.files([])}
        assert (nested / "big.md").resolve() not in scanned
        assert (claude / "big.md").resolve() not in scanned
        assert any(p.name == "check_standards.py" for p in scanned)
    finally:
        shutil.rmtree(nested, ignore_errors=True)
        shutil.rmtree(claude, ignore_errors=True)
