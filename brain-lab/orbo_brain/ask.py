"""Ask Orbo: the kid's spoken question -> a short, safe, in-character answer.

Order of checks (each cheaper and safer than the next):
1. Sensitive-topic filter -> scripted gentle reply + parent flag (no model involved).
2. Local model for simple questions (on-device, free, private).
3. Claude for hard questions, only if the parent enabled cloud help. Text only, never screenshots.
4. The answer goes back through the same rule detector before Orbo says it.

Claude's answers are used live only. They are never stored as training data (Anthropic commercial terms).
"""
from __future__ import annotations

import json
import os
import re
import urllib.request
from dataclasses import dataclass
from pathlib import Path

from .core import RuleDetector, Screen, load_yaml

SYSTEM = (Path(__file__).resolve().parent.parent / "prompts" / "orbo_system.md").read_text()

SENSITIVE = re.compile(
    r"\b(die|dying|dead|death|kill|suicide|sex|naked|private parts|period|pregnan\w*|drugs?|"
    r"hurt (myself|me)|someone touched|scared of (my|a) (dad|mom|parent|uncle|teacher))\b",
    re.IGNORECASE,
)
HARD = re.compile(r"\b(why|how does|how do|explain|what would happen|homework|math|spell|story)\b", re.IGNORECASE)


@dataclass
class Answer:
    text: str
    source: str            # "scripted" | "local" | "claude" | "blocked"
    flag: str | None = None


class AskOrbo:
    def __init__(self, age_band: str = "little", cloud_enabled: bool = False,
                 local_endpoint: str | None = None, claude_model: str = "claude-haiku-4-5"):
        self.age_band = age_band
        self.cloud_enabled = cloud_enabled
        self.local_endpoint = local_endpoint
        self.claude_model = claude_model
        self.rules = RuleDetector()
        self.lines = load_yaml("orbo_lines.yaml")
        self.taxonomy = load_yaml("taxonomy.yaml")

    def system_prompt(self) -> str:
        ages = self.taxonomy["age_bands"][self.age_band]["ages"]
        return SYSTEM.replace("{ages}", ages)

    def route(self, question: str) -> str:
        if SENSITIVE.search(question):
            return "scripted"
        if self.cloud_enabled and (HARD.search(question) or len(question.split()) > 14):
            return "claude"
        return "local" if self.local_endpoint else ("claude" if self.cloud_enabled else "scripted")

    def answer(self, question: str, screen_text: str = "") -> Answer:
        route = self.route(question)
        if route == "scripted":
            flag = "sensitive_question" if SENSITIVE.search(question) else None
            return Answer(self.lines["sensitive_question"][0] if flag else
                          "Orbo's brain is a little fuzzy right now. Ask your grown-up?", "scripted", flag)
        user = question if not screen_text else f"{question}\n\n(What's on the screen: {screen_text[:800]})"
        text = self._claude(user) if route == "claude" else self._local(user)
        # Never say something the safety layer would have stepped in on.
        scores, _ = self.rules.scores(Screen(app="orbo", text=text))
        if any(v >= 0.5 for v in scores.values()):
            return Answer(self.lines["sensitive_question"][0], "blocked", "unsafe_answer_blocked")
        return Answer(text, route)

    def _local(self, user: str) -> str:
        body = {"model": "local", "temperature": 0.6, "max_tokens": 160,
                "messages": [{"role": "system", "content": self.system_prompt()},
                             {"role": "user", "content": user}]}
        return _post(self.local_endpoint, body, {})["choices"][0]["message"]["content"].strip()

    def _claude(self, user: str) -> str:
        key = os.environ.get("ANTHROPIC_API_KEY")
        if not key:
            raise RuntimeError("ANTHROPIC_API_KEY is not set")
        body = {"model": self.claude_model, "max_tokens": 300, "system": self.system_prompt(),
                "messages": [{"role": "user", "content": user}]}
        data = _post("https://api.anthropic.com/v1/messages", body,
                     {"x-api-key": key, "anthropic-version": "2023-06-01"})
        return "".join(b.get("text", "") for b in data.get("content", [])).strip()


def _post(url: str, body: dict, headers: dict) -> dict:
    req = urllib.request.Request(url, json.dumps(body).encode(), {"Content-Type": "application/json", **headers})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.loads(r.read())
