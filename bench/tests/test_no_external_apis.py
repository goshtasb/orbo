"""The external-API guard (Ashkan, 2026-10-07): only Orbo's own on-device models may be benchmarked.

Two halves: the LocalLlamaAdapter loopback guard, and a grep of bench/ code for vendor imports or calls. The
vendor names below appear in THIS file only; the grep excludes this file and Markdown docs.
"""
from __future__ import annotations

import re
from pathlib import Path

import pytest

from orbo_bench import BENCH_ROOT
from orbo_bench.adapters import LocalLlamaAdapter, make_adapter, require_loopback

FORBIDDEN = re.compile(r"ask_claude|anthropic|gemini|openai", re.IGNORECASE)
THIS_FILE = Path(__file__).resolve()
SKIP_SUFFIXES = {".md"}
SKIP_DIRS = {"store", "__pycache__", ".pytest_cache"}


@pytest.mark.parametrize("endpoint", [
    "https://api.anthropic.com/v1/messages",
    "http://10.0.0.5:8080/v1/chat/completions",
    "https://generativelanguage.example/v1",
    "http://127.0.0.1.evil.example:8080/v1/chat/completions",
    "ftp://127.0.0.1/x",
    "127.0.0.1:8080",
])
def test_adapter_guard_rejects_non_loopback_or_odd_endpoints(endpoint):
    with pytest.raises(ValueError):
        LocalLlamaAdapter(endpoint)


@pytest.mark.parametrize("endpoint", [
    "http://127.0.0.1:8080",
    "http://127.0.0.1:8080/v1/chat/completions",
    "http://localhost:8080/v1/chat/completions",
    "http://[::1]:8080/v1/chat/completions",
])
def test_adapter_guard_accepts_loopback(endpoint):
    assert LocalLlamaAdapter(endpoint).endpoint == endpoint
    assert require_loopback(endpoint) == endpoint


def test_make_adapter_knows_only_scripted_and_local():
    assert make_adapter("scripted", None).name == "scripted"
    assert make_adapter("local", "http://127.0.0.1:8080").name == "local"
    with pytest.raises(ValueError):
        make_adapter("local", None)
    with pytest.raises(ValueError):
        make_adapter("vendor", "http://127.0.0.1:8080")


def test_bench_code_has_no_external_model_api_references():
    offenders = []
    for path in sorted(BENCH_ROOT.rglob("*")):
        if not path.is_file() or path.resolve() == THIS_FILE or path.suffix in SKIP_SUFFIXES:
            continue
        if set(path.relative_to(BENCH_ROOT).parts) & SKIP_DIRS:
            continue
        for n, line in enumerate(path.read_text(errors="replace").splitlines(), 1):
            if FORBIDDEN.search(line):
                offenders.append(f"{path.relative_to(BENCH_ROOT)}:{n}: {line.strip()}")
    assert offenders == [], "external model API reference(s) in bench/:\n" + "\n".join(offenders)
