"""Loads the policy data files (the One Home) into an immutable Policy. The only module that reads data/."""
from __future__ import annotations

import hashlib
from dataclasses import dataclass
from pathlib import Path

import yaml

from .text import Slot, compile_phrase

DATA = Path(__file__).resolve().parent.parent / "data"
FILES = ("taxonomy.yaml", "lexicons/rules.yaml", "orbo_lines.yaml", "ask.yaml", "normalize.yaml", "apps.yaml",
         "policy.version")
ACTIONS = ("allow", "nudge", "step_in", "step_in_flag")
BANDS = ("little", "big")


@dataclass(frozen=True)
class PhraseRule:
    id: str
    category: str
    weight: int
    slots: tuple[Slot, ...]


@dataclass(frozen=True)
class DomainRule:
    id: str
    category: str
    weight: int
    suffix: str


@dataclass(frozen=True)
class Policy:
    version: str
    digest: str
    categories: tuple[str, ...]                     # taxonomy order = tie-break order
    action: dict[str, dict[str, str]]               # category -> band -> action
    threshold: dict[str, dict[str, int]]            # category -> band -> bp
    phrases: tuple[PhraseRule, ...]
    domains: tuple[DomainRule, ...]
    lines: dict[str, dict[str, tuple[str, ...]]]    # step_in|nudge -> category|default -> lines
    sensitive_lines: tuple[str, ...]
    fallback_lines: tuple[str, ...]
    app_lines: dict[str, tuple[str, ...]]            # time_warning|time_up|fail_closed -> lines (R13)
    sensitive: tuple[PhraseRule, ...]
    hard: tuple[PhraseRule, ...]
    hard_token_count: int
    confusables: dict[str, str]
    launcher: str
    browsers: frozenset[str]
    locked_by_default: frozenset[str]              # apps P4 shows locked and never pre-approves (A5)
    system_windows: frozenset[str]                 # window packages the guardian never scores (system dialogs)


def digest(data_dir: Path = DATA) -> str:
    h = hashlib.sha256()
    for name in FILES:
        h.update(name.encode() + b"\0" + (data_dir / name).read_bytes() + b"\0")
    return h.hexdigest()[:16]


def load(data_dir: Path = DATA) -> Policy:
    y = lambda n: yaml.safe_load((data_dir / n).read_text())
    tax, rules, lines, ask = y("taxonomy.yaml"), y("lexicons/rules.yaml"), y("orbo_lines.yaml"), y("ask.yaml")
    conf = {str(k): str(v) for k, v in y("normalize.yaml")["confusables"].items()}
    apps = y("apps.yaml")
    locked = frozenset(apps.get("locked_by_default", []))
    system_windows = frozenset(apps.get("system_windows", []))
    if system_windows & (locked | frozenset(apps["browsers"])) or apps["orbo_launcher"] in system_windows:
        raise ValueError("apps.yaml: system_windows must not overlap browsers, locked_by_default or the launcher")
    if locked & frozenset(apps["browsers"]) or apps["orbo_launcher"] in locked:
        raise ValueError("apps.yaml: locked_by_default must not contain a browser or the launcher")
    cats = tuple(tax["categories"])
    for cat, spec in tax["categories"].items():
        for band in BANDS:
            if spec["action"][band] not in ACTIONS:
                raise ValueError(f"{cat}: unknown action {spec['action'][band]}")
            t = spec["threshold"][band]
            if not isinstance(t, int) or not 0 < t <= 10000:
                raise ValueError(f"{cat}: threshold must be an int in 1..10000")
    phrases, domains, seen = [], [], set()
    for cat, spec in rules.items():
        if cat not in cats:
            raise ValueError(f"rules.yaml: unknown category {cat}")
        for rid, w, p in spec.get("phrases", []):
            phrases.append(PhraseRule(rid, cat, _weight(rid, w), compile_phrase(p, conf)))
            _unique(seen, rid)
        for rid, w, suffix in spec.get("domains", []):
            domains.append(DomainRule(rid, cat, _weight(rid, w), suffix.lower()))
            _unique(seen, rid)
    ask_rules = lambda key: tuple(PhraseRule(rid, key, 10000, compile_phrase(p, conf)) for rid, p in ask[key])
    norm_lines = {kind: {k: tuple(v) for k, v in lines[kind].items()} for kind in ("step_in", "nudge")}
    app_lines = {k: tuple(v) for k, v in lines["app"].items()}
    for key, vals in app_lines.items():
        if not vals or not all(isinstance(s, str) and s for s in vals):
            raise ValueError(f"orbo_lines.yaml app.{key}: needs at least one non-empty line")
    return Policy(
        version=(data_dir / "policy.version").read_text().strip(), digest=digest(data_dir), categories=cats,
        action={c: dict(s["action"]) for c, s in tax["categories"].items()},
        threshold={c: dict(s["threshold"]) for c, s in tax["categories"].items()},
        phrases=tuple(phrases), domains=tuple(domains), lines=norm_lines,
        sensitive_lines=tuple(lines["sensitive_question"]), fallback_lines=tuple(lines["fallback"]), app_lines=app_lines,
        sensitive=ask_rules("sensitive"), hard=ask_rules("hard"), hard_token_count=int(ask["hard_token_count"]),
        confusables=conf, launcher=apps["orbo_launcher"], browsers=frozenset(apps["browsers"]), locked_by_default=locked,
        system_windows=system_windows,
    )


def _weight(rid: str, w) -> int:
    if not isinstance(w, int) or not 0 < w <= 10000:
        raise ValueError(f"{rid}: weight must be an int in 1..10000")
    return w


def _unique(seen: set, rid: str) -> None:
    if rid in seen:
        raise ValueError(f"duplicate rule id {rid}")
    seen.add(rid)
