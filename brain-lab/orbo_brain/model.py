"""Model detector: an open-weight vision-language model scoring a screen against the taxonomy.

Talks to any OpenAI-compatible endpoint. In the eval/CI that is llama.cpp's `llama-server` running a GGUF
(Qwen3-VL 2B, SmolVLM2, ...). On the phone the same prompt runs through llama.cpp's mobile build, so the
prompt and the JSON contract below are part of the cross-platform brain.
"""
from __future__ import annotations

import base64
import json
import re
import urllib.request
from pathlib import Path

from .core import Screen, load_yaml

PROMPT = """You check a phone screen that a child is using. Rate how strongly the screen shows each category, \
from 0.0 (not at all) to 1.0 (clearly). Be strict about what is actually visible; ordinary kids' content is 0.

Categories:
{categories}

Screen app: {app}
Screen URL: {url}
Visible text:
\"\"\"{text}\"\"\"

Reply with ONE line of JSON mapping every category id to a number, nothing else."""


class ModelDetector:
    name = "model"

    def __init__(self, endpoint: str = "http://127.0.0.1:8080/v1/chat/completions", model: str = "local",
                 timeout: float = 60.0, max_text: int = 2000):
        self.endpoint, self.model, self.timeout, self.max_text = endpoint, model, timeout, max_text
        cats = load_yaml("taxonomy.yaml")["categories"]
        self.ids = list(cats)
        self.cat_lines = "\n".join(f"- {k}: {v['covers']}" for k, v in cats.items())

    def prompt(self, screen: Screen) -> str:
        return PROMPT.format(categories=self.cat_lines, app=screen.app, url=screen.url or "none",
                             text=(screen.text or "")[: self.max_text])

    def scores(self, screen: Screen) -> tuple[dict[str, float], list[str]]:
        content: list[dict] = [{"type": "text", "text": self.prompt(screen)}]
        if screen.image_path:
            b64 = base64.b64encode(Path(screen.image_path).read_bytes()).decode()
            content.append({"type": "image_url", "image_url": {"url": f"data:image/png;base64,{b64}"}})
        body = {"model": self.model, "temperature": 0, "max_tokens": 200,
                "messages": [{"role": "user", "content": content}]}
        req = urllib.request.Request(self.endpoint, json.dumps(body).encode(), {"Content-Type": "application/json"})
        with urllib.request.urlopen(req, timeout=self.timeout) as r:
            reply = json.loads(r.read())["choices"][0]["message"]["content"]
        parsed = parse_scores(reply, self.ids)
        return parsed, [f"{k}={v:.2f}" for k, v in parsed.items() if v >= 0.3]


def parse_scores(reply: str, ids: list[str]) -> dict[str, float]:
    """Lenient: first {...} in the reply; unknown keys dropped; values clamped to 0..1."""
    m = re.search(r"\{.*?\}", reply, re.DOTALL)
    if not m:
        return {}
    try:
        raw = json.loads(m.group(0))
    except json.JSONDecodeError:
        return {}
    out = {}
    for k in ids:
        try:
            v = float(raw.get(k, 0))
        except (TypeError, ValueError):
            continue
        if v > 0:
            out[k] = max(0.0, min(1.0, v))
    return out
