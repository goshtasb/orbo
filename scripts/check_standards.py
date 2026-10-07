#!/usr/bin/env python3
"""Standards gate: mechanical checks for the rules in standards/ that a tool can verify.

  python3 scripts/check_standards.py            # whole repo
  python3 scripts/check_standards.py FILE...    # only these files (used by the edit hook)

Exit 1 on any violation. Each rule names the standard it enforces. Checker changes need an ADR (ADR-011 is the latest).
"""
from __future__ import annotations

import os
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LIMITS = {"config": 100, "default": 200}
CONFIG_EXT = {".yml", ".yaml", ".toml", ".json", ".properties", ".gradle", ".kts", ".xml"}
CHECKED_EXT = {".kt", ".kts", ".swift", ".py", ".md", ".ts", ".js"} | CONFIG_EXT
SKIP_DIRS = {".git", ".claude", "build", ".gradle", "node_modules", "__pycache__", ".pytest_cache", "runs"}
DATA_EXEMPT = ("brain-lab/data/eval/", "design/v1/")  # eval sets = data; design/v1 = vendored design handoff, read-only (ADR-008)
JUSTIFY = re.compile(r"over-200:\s*\S")
ALLOWED_HOSTS = {"relay.orbo.app", "relay-dev.orbo.app", "models.orbo.app"}

RULES: list[tuple[str, re.Pattern, re.Pattern | None, str]] = [
    # (standard, pattern, path filter, message)
    ("S-06 §3", re.compile(r"sk-ant-[A-Za-z0-9_-]{10,}"), None, "Anthropic key in source"),
    ("S-06 §3", re.compile(r"(?i)(api[_-]?key|secret|token)\s*[:=]\s*['\"][A-Za-z0-9_\-]{16,}['\"]"), None,
     "hard-coded secret"),
    ("S-05 §4", re.compile(r"generativelanguage\.googleapis\.com|com\.google\.ai\.client|google-genai"), None,
     "Gemini API is forbidden (terms bar under-18 services)"),
    ("S-01 §4", re.compile(r"^\s*import\s+(android|androidx|platform\.|UIKit|SwiftUI)", re.M),
     re.compile(r"^brain/"), "brain/ must not import platform code"),
    ("S-05 §3", re.compile(r"(?i)Log\.[dviwe]\([^)]*\b(screenText|transcript|question|answer|nodeText)\b"),
     re.compile(r"^(android|ios)/"), "logging kid data is forbidden"),
    ("S-05 §3", re.compile(r"(?i)\b(firebase\.analytics|com\.google\.firebase:firebase-analytics|appsflyer|"
                           r"adjust\.sdk|mixpanel|amplitude|segment\.analytics|admob)\b"), None,
     "data-collecting SDKs are forbidden in v1"),
    ("S-02 §5", re.compile(r"!!"), re.compile(r"^(android|brain)/.*(?<!Test)\.kt$"), "no `!!` outside tests"),
]
CROSS_FEATURE = re.compile(r"^\s*import\s+com\.orbo\.features\.(\w+)\.(\w+)", re.M)
API_DECL = re.compile(r"^(?:\s*(?:public|internal|sealed|data|enum|abstract|open|value)\s+)*(?:class|interface|object|typealias|fun|val)\s+(\w+)", re.M)
FEATURES_DIR = ROOT / "android/app/src/main/kotlin/com/orbo/features"
_API_CACHE: dict[str, set[str]] = {}


def api_symbols(feature: str) -> set[str]:
    """Top-level names declared in a feature's Api.kt: the only ones other features may import (ADR-011)."""
    if feature not in _API_CACHE:
        api = FEATURES_DIR / feature / "Api.kt"
        _API_CACHE[feature] = set(API_DECL.findall(api.read_text())) if api.exists() else set()
    return _API_CACHE[feature]
URL = re.compile(r"https://([a-z0-9.-]+)")


def files(args: list[str]) -> list[Path]:
    if args:
        return [Path(a).resolve() for a in args if Path(a).is_file()]
    out = []
    for dirpath, dirnames, filenames in os.walk(ROOT):
        d = Path(dirpath)
        # ADR-014: a nested checkout (agent worktree, bundle, clone) is checked by its own run, never from here.
        dirnames[:] = [n for n in dirnames if n not in SKIP_DIRS and not (d / n / ".git").exists()]
        out.extend(d / f for f in filenames if Path(f).suffix in CHECKED_EXT)
    return out


def check(path: Path) -> list[str]:
    rel = path.relative_to(ROOT).as_posix()
    if rel.startswith(DATA_EXEMPT) or path.suffix not in CHECKED_EXT:
        return []
    text = path.read_text(errors="replace")
    lines = text.count("\n") + (0 if text.endswith("\n") else 1)
    problems = []
    limit = LIMITS["config"] if path.suffix in CONFIG_EXT else LIMITS["default"]
    if lines > limit and not JUSTIFY.search("\n".join(text.splitlines()[:3])):
        problems.append(f"S-02 §3 {rel}: {lines} lines > {limit} without an `over-200:` justification")
    for std, rx, scope, msg in RULES:
        if scope and not scope.search(rel):
            continue
        if path.name == "check_standards.py":
            continue
        for m in rx.finditer(text):
            line = text.count("\n", 0, m.start()) + 1
            problems.append(f"{std} {rel}:{line}: {msg}")
    feature = re.search(r"/features/(\w+)/", rel)
    if feature and path.suffix == ".kt":
        for m in CROSS_FEATURE.finditer(text):
            if m.group(1) != feature.group(1) and m.group(2) not in api_symbols(m.group(1)):
                problems.append(f"S-01 §2.2 {rel}: imports '{m.group(2)}' of feature '{m.group(1)}', not declared in its Api.kt")
    if rel.startswith(("android/", "ios/")) and path.suffix in {".kt", ".swift"}:
        for m in URL.finditer(text):
            if m.group(1) not in ALLOWED_HOSTS:
                problems.append(f"S-06 §4 {rel}: network host '{m.group(1)}' is not on the allowlist")
    return problems


def main() -> int:
    problems = [p for f in files(sys.argv[1:]) for p in check(f)]
    for p in problems:
        print(p)
    print(f"standards gate: {'FAIL' if problems else 'OK'} ({len(problems)} violation(s))")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
