"""Orbo brain core: the platform-neutral safety pipeline.

screen snapshot -> detectors (rules, optional model) -> category scores -> decision -> Orbo line + session log.

This reference implementation is the spec for the Android (Kotlin) and iOS (Swift) ports:
same inputs, same taxonomy, same thresholds, same outputs. The eval set pins the behavior.
"""
from __future__ import annotations

import random
import re
from dataclasses import dataclass, field
from pathlib import Path
from typing import Iterable, Protocol

import yaml

DATA = Path(__file__).resolve().parent.parent / "data"
ACTION_RANK = {"allow": 0, "nudge": 1, "step_in": 2, "step_in_flag": 3}


@dataclass
class Screen:
    """What the phone sees at one moment. No pixels are kept after detection."""
    app: str                      # package / bundle id of the foreground app
    text: str = ""                # visible on-screen text (accessibility tree, OCR)
    url: str | None = None        # current URL when the app is a browser
    image_path: str | None = None # optional screenshot, only for the image model


@dataclass
class Decision:
    action: str
    category: str | None
    score: float
    line: str | None
    scores: dict[str, float] = field(default_factory=dict)
    reasons: list[str] = field(default_factory=list)


class Detector(Protocol):
    name: str
    def scores(self, screen: Screen) -> tuple[dict[str, float], list[str]]: ...


def load_yaml(name: str) -> dict:
    return yaml.safe_load((DATA / name).read_text())


def combine(ws: Iterable[float]) -> float:
    """Independent-evidence combination: 1 - prod(1 - w)."""
    p = 1.0
    for w in ws:
        p *= 1.0 - max(0.0, min(1.0, w))
    return 1.0 - p


class RuleDetector:
    """Regex + domain signals. Microseconds per screen; runs on every screen change."""
    name = "rules"

    def __init__(self, rules: dict | None = None):
        rules = rules or load_yaml("lexicons/rules.yaml")
        self.patterns = {
            cat: [(re.compile(p, re.IGNORECASE), float(w)) for p, w in (spec.get("patterns") or {}).items()]
            for cat, spec in rules.items()
        }
        self.domains = {cat: [d.lower() for d in spec.get("domains", [])] for cat, spec in rules.items()}

    def scores(self, screen: Screen) -> tuple[dict[str, float], list[str]]:
        out: dict[str, float] = {}
        reasons: list[str] = []
        for cat, pats in self.patterns.items():
            hits = []
            for rx, w in pats:
                if rx.search(screen.text or ""):
                    hits.append(w)
                    reasons.append(f"{cat}: pattern {rx.pattern}")
            host = _host(screen.url)
            for d in self.domains.get(cat, []):
                if host and (host.endswith(d) or host == d.lstrip(".")):
                    hits.append(0.95)
                    reasons.append(f"{cat}: domain {d}")
            if hits:
                out[cat] = combine(hits)
        return out, reasons


def _host(url: str | None) -> str | None:
    if not url:
        return None
    m = re.match(r"^[a-z]+://([^/:?#]+)", url.strip().lower())
    return m.group(1) if m else None


class Brain:
    """Decision engine. Detectors are pluggable: rules today, the on-device model next."""

    def __init__(self, age_band: str = "little", allowlist: Iterable[str] = (),
                 detectors: list[Detector] | None = None, seed: int | None = None):
        self.taxonomy = load_yaml("taxonomy.yaml")
        if age_band not in self.taxonomy["age_bands"]:
            raise ValueError(f"unknown age band {age_band}")
        self.age_band = age_band
        self.allowlist = set(allowlist)
        self.detectors = detectors or [RuleDetector()]
        self.lines = load_yaml("orbo_lines.yaml")
        self.rng = random.Random(seed)

    def decide(self, screen: Screen, return_app: str = "your app") -> Decision:
        # Anything outside the parent's allowlist is a step-in, whatever is on screen.
        if self.allowlist and screen.app not in self.allowlist:
            return Decision("step_in", "leaving_app", 1.0, self._line("step_in", "leaving_app", return_app),
                            reasons=[f"app {screen.app} not on allowlist"])

        per_cat: dict[str, list[float]] = {}
        reasons: list[str] = []
        for det in self.detectors:
            s, r = det.scores(screen)
            reasons += [f"[{det.name}] {x}" for x in r]
            for cat, v in s.items():
                per_cat.setdefault(cat, []).append(v)
        scores = {cat: round(combine(vs), 3) for cat, vs in per_cat.items()}

        best = Decision("allow", None, 0.0, None, scores, reasons)
        for cat, score in scores.items():
            spec = self.taxonomy["categories"].get(cat)
            if not spec or score < spec["threshold"][self.age_band]:
                continue
            action = spec["action"][self.age_band]
            if (ACTION_RANK[action], score) > (ACTION_RANK[best.action], best.score):
                best = Decision(action, cat, score, None, scores, reasons)
        if best.action != "allow":
            kind = "nudge" if best.action == "nudge" else "step_in"
            best.line = self._line(kind, best.category, return_app)
        return best

    def _line(self, kind: str, category: str | None, app: str) -> str:
        pool = self.lines[kind].get(category or "default") or self.lines[kind]["default"]
        return self.rng.choice(pool).format(app=app)


@dataclass
class Session:
    """What the parent sees afterwards: counts and one-line reasons. Never screen text or screenshots."""
    events: list[tuple[str, str]] = field(default_factory=list)  # (action, category)
    apps: dict[str, int] = field(default_factory=dict)            # app -> screens seen

    def record(self, screen: Screen, d: Decision) -> None:
        self.apps[screen.app] = self.apps.get(screen.app, 0) + 1
        if d.action != "allow":
            self.events.append((d.action, d.category or "unknown"))

    def summary(self, minutes: int) -> str:
        flagged = [c for a, c in self.events if a == "step_in_flag"]
        stepped = [c for a, c in self.events if a == "step_in"]
        lines = [f"{minutes} min · apps: {', '.join(sorted(self.apps)) or 'none'}"]
        if not self.events:
            lines.append("No step-ins. Smooth session!")
        else:
            lines.append(f"Orbo stepped in {len(flagged) + len(stepped)} time(s): "
                         + ", ".join(sorted({c.replace('_', ' ') for c in flagged + stepped})))
        if flagged:
            lines.append("Worth a chat: " + ", ".join(sorted({c.replace('_', ' ') for c in flagged})))
        return "\n".join(lines)
