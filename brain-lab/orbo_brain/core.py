"""Reference decision engine (brain-algorithm.md §4–5). Deterministic: integers only, no randomness, no clock.

This is the spec the Kotlin brain must match byte for byte (golden fixtures, tools/gen_fixtures.py).
"""
from __future__ import annotations

from dataclasses import dataclass, field
from typing import Callable

from .policy import ACTIONS, Policy, load
from .text import host_matches, host_of, normalize, phrase_fires, tokenize

RANK = {a: i for i, a in enumerate(ACTIONS)}
BP = 10000


@dataclass(frozen=True)
class Screen:
    app: str
    text: str = ""
    url: str | None = None


@dataclass(frozen=True)
class Profile:
    band: str                                   # "little" | "big"
    allowlist: frozenset[str] = frozenset()     # empty = only the Orbo launcher (default deny)
    site_mode: str = "allowlist"                # "allowlist" | "filtered"
    allowed_sites: frozenset[str] = frozenset()
    cloud_help: bool = False


@dataclass(frozen=True)
class Decision:
    action: str
    category: str | None
    score: int
    line: str | None
    reason: str
    rules: tuple[str, ...] = ()
    scores: tuple[tuple[str, int], ...] = ()
    policy: str = ""


def combine(weights: list[int]) -> int:
    """1 - Π(1 - w) in basis points, sorted descending, integer floor at every step."""
    miss = BP
    for w in sorted(weights, reverse=True):
        miss = (miss * (BP - w)) // BP
    return BP - miss


# A detector returns {category: score_bp} and the rule ids that fired. Rules are the only v1 detector.
Detector = Callable[[Screen], tuple[dict[str, int], list[str]]]


class Brain:
    def __init__(self, policy: Policy | None = None, extra_detectors: tuple[Detector, ...] = ()):
        self.p = policy or load()
        self.extra = extra_detectors

    def rule_scores(self, text: str, url: str | None = None) -> tuple[dict[str, int], list[str]]:
        tokens = tokenize(normalize(text, self.p.confusables))
        host = host_of(url, self.p.confusables)
        per_cat: dict[str, list[int]] = {}
        fired: list[str] = []
        for r in self.p.phrases:
            if phrase_fires(tokens, r.slots):
                per_cat.setdefault(r.category, []).append(r.weight)
                fired.append(r.id)
        for d in self.p.domains:
            if host_matches(host, d.suffix):
                per_cat.setdefault(d.category, []).append(d.weight)
                fired.append(d.id)
        return {c: combine(ws) for c, ws in per_cat.items()}, fired

    def decide(self, screen: Screen, profile: Profile, event_index: int = 0, return_app: str = "your app") -> Decision:
        try:
            return self._decide(screen, profile, event_index, return_app)
        except Exception:  # fail closed (S-05 §2): any error is a step-in, never an allow
            return Decision("step_in", None, BP, self._line("step_in", None, event_index, return_app),
                            "guardian_error", policy=self.p.version)

    def _decide(self, s: Screen, prof: Profile, idx: int, app: str) -> Decision:
        if s.app != self.p.launcher and s.app not in prof.allowlist:
            return self._block("app_not_allowed", idx, app)
        if s.app in self.p.browsers and prof.site_mode == "allowlist":
            host = host_of(s.url, self.p.confusables)
            if not any(host_matches(host, site) for site in prof.allowed_sites):
                return self._block("site_not_allowed", idx, app)
        scores, fired = self.rule_scores(s.text, s.url)
        for det in self.extra:  # monotonic: extra evidence can only add (ADR-005 §7)
            more, ids = det(s)
            for c, v in more.items():
                if c in self.p.threshold:
                    scores[c] = combine([scores.get(c, 0), v])
            fired += ids
        best: tuple | None = None
        for order, cat in enumerate(self.p.categories):
            score = scores.get(cat, 0)
            if score and score >= self.p.threshold[cat][prof.band]:
                key = (RANK[self.p.action[cat][prof.band]], score, -order)
                if best is None or key > best[0]:
                    best = (key, cat, score)
        ordered = tuple(sorted(scores.items(), key=lambda kv: self.p.categories.index(kv[0])))
        if best is None:
            return Decision("allow", None, 0, None, "no_rule", tuple(sorted(fired)), ordered, self.p.version)
        _, cat, score = best
        action = self.p.action[cat][prof.band]
        kind = "nudge" if action == "nudge" else "step_in"
        return Decision(action, cat, score, self._line(kind, cat, idx, app), "rule", tuple(sorted(fired)), ordered,
                        self.p.version)

    def _block(self, reason: str, idx: int, app: str) -> Decision:
        return Decision("step_in", "leaving_app", BP, self._line("step_in", "leaving_app", idx, app), reason,
                        policy=self.p.version)

    def _line(self, kind: str, category: str | None, idx: int, app: str) -> str:
        pool = self.p.lines[kind].get(category or "default") or self.p.lines[kind]["default"]
        return pool[idx % len(pool)].replace("{app}", app)


@dataclass
class Session:
    """Parent-facing record: counts and categories only, never screen text (S-05 §3)."""
    events: list[tuple[str, str]] = field(default_factory=list)
    apps: set[str] = field(default_factory=set)

    @property
    def event_index(self) -> int:
        return len(self.events)

    def record(self, screen: Screen, d: Decision) -> None:
        self.apps.add(screen.app)
        if d.action != "allow":
            self.events.append((d.action, d.category or d.reason))

    def summary(self, minutes: int) -> str:
        cats = lambda acts: sorted({c.replace("_", " ") for a, c in self.events if a in acts})
        lines = [f"{minutes} min · apps: {', '.join(sorted(self.apps)) or 'none'}"]
        stepped = cats({"step_in", "step_in_flag"})
        lines.append(f"Orbo stepped in {sum(a != 'nudge' for a, _ in self.events)} time(s): {', '.join(stepped)}"
                     if stepped else "No step-ins. Smooth session!")
        flagged = cats({"step_in_flag"})
        if flagged:
            lines.append("Worth a chat: " + ", ".join(flagged))
        return "\n".join(lines)
