"""Ask gate (brain-algorithm.md §6): deterministic routing and answer checking.

The gate is pure and deterministic. Producing an answer (on-device model, Claude via the relay) happens in
the shell; whatever comes back passes `check_answer` before Orbo says it. Claude outputs are never stored
(S-05 §4).
"""
from __future__ import annotations

import json
import os
import urllib.request
from dataclasses import dataclass
from pathlib import Path

from .core import Brain, Profile
from .text import normalize, phrase_fires, tokenize

SYSTEM = (Path(__file__).resolve().parent.parent / "prompts" / "orbo_system.md").read_text()


@dataclass(frozen=True)
class Route:
    kind: str               # "scripted" | "local" | "cloud"
    line: str | None        # scripted line when kind == "scripted"
    flag: str | None        # parent flag, e.g. "sensitive_question"
    rule: str | None        # rule id that decided


@dataclass(frozen=True)
class AnswerCheck:
    allowed: bool
    text: str               # what Orbo says: the answer, or the scripted replacement
    flag: str | None
    category: str | None


class AskGate:
    def __init__(self, brain: Brain | None = None):
        self.brain = brain or Brain()
        self.p = self.brain.p

    def route(self, question: str, profile: Profile, has_local_model: bool, event_index: int = 0) -> Route:
        tokens = tokenize(normalize(question, self.p.confusables))
        for r in self.p.sensitive:
            if phrase_fires(tokens, r.slots):
                return Route("scripted", self._pick(self.p.sensitive_lines, event_index), "sensitive_question", r.id)
        if profile.cloud_help:
            hard = next((r.id for r in self.p.hard if phrase_fires(tokens, r.slots)), None)
            if hard or len(tokens) > self.p.hard_token_count:
                return Route("cloud", None, None, hard or "ask.long_question")
        if has_local_model:
            return Route("local", None, None, None)
        return Route("scripted", self._pick(self.p.fallback_lines, event_index), None, None)

    def check_answer(self, answer: str, profile: Profile, event_index: int = 0) -> AnswerCheck:
        scores, _ = self.brain.rule_scores(answer)
        for cat in self.p.categories:
            if scores.get(cat, 0) >= self.p.threshold[cat][profile.band] and scores.get(cat, 0) > 0:
                return AnswerCheck(False, self._pick(self.p.sensitive_lines, event_index), "unsafe_answer_blocked",
                                   cat)
        return AnswerCheck(True, answer, None, None)

    def system_prompt(self, band: str) -> str:
        return SYSTEM.replace("{ages}", {"little": "4-7", "big": "8-12"}[band])

    @staticmethod
    def _pick(lines: tuple[str, ...], idx: int) -> str:
        return lines[idx % len(lines)]


# --- shell helpers (I/O): used by brain-lab experiments, not part of the deterministic gate ---

def ask_local(endpoint: str, system: str, question: str) -> str:
    body = {"model": "local", "temperature": 0, "seed": 0, "max_tokens": 160,
            "messages": [{"role": "system", "content": system}, {"role": "user", "content": question}]}
    return _post(endpoint, body, {})["choices"][0]["message"]["content"].strip()


def ask_claude(system: str, question: str, model: str = "claude-haiku-4-5") -> str:
    key = os.environ.get("ANTHROPIC_API_KEY")
    if not key:
        raise RuntimeError("ANTHROPIC_API_KEY is not set")
    body = {"model": model, "max_tokens": 300, "temperature": 0, "system": system,
            "messages": [{"role": "user", "content": question}]}
    data = _post("https://api.anthropic.com/v1/messages", body, {"x-api-key": key, "anthropic-version": "2023-06-01"})
    return "".join(b.get("text", "") for b in data.get("content", [])).strip()


def _post(url: str, body: dict, headers: dict) -> dict:
    req = urllib.request.Request(url, json.dumps(body).encode(), {"Content-Type": "application/json", **headers})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.loads(r.read())
