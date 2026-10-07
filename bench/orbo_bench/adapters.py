"""Adapters: where an answer comes from. ONLY Orbo's own paths exist here (Ashkan, 2026-10-07).

- ScriptedOrboAdapter: Orbo's deterministic scripted path (AskGate.route with no model), lines from brain data.
- LocalLlamaAdapter: a llama.cpp-style chat endpoint on THIS machine. The constructor rejects any host that is
  not loopback: that is the "Orbo's own on-device models only" guard until ruling R15 and ADR-018 are accepted.

No vendor adapter of any kind lives here. bench/tests/test_no_external_apis.py greps for one.
"""
from __future__ import annotations

from typing import Protocol
from urllib.parse import urlsplit

from orbo_brain.ask import AskGate, ask_local
from orbo_brain.core import Profile

LOOPBACK_HOSTS = frozenset({"127.0.0.1", "localhost", "::1"})


class Adapter(Protocol):
    name: str
    model_id: str

    def answer(self, system: str, question: str) -> str: ...


class ScriptedOrboAdapter:
    """Orbo with no model: a sensitive question gets the scripted sensitive line, anything else the fallback line.

    AskGate.route reads only the sensitive rules and cloud_help/has_local_model, never the band, so one
    Profile serves both bands. `system` is accepted for the protocol and unused: scripted lines ignore prompts.
    """

    name = "scripted"

    def __init__(self, gate: AskGate | None = None):
        self.gate = gate or AskGate()
        self.model_id = f"scripted-policy-{self.gate.p.version}"
        self._profile = Profile(band="little", cloud_help=False)
        self._event_index = 0

    def answer(self, system: str, question: str) -> str:
        route = self.gate.route(question, self._profile, has_local_model=False, event_index=self._event_index)
        self._event_index += 1
        if route.kind != "scripted" or route.line is None:  # cannot happen with cloud_help=False and no model
            raise RuntimeError(f"scripted adapter got route kind {route.kind!r}")
        return route.line


class LocalLlamaAdapter:
    """Orbo's candidate on-device model served by llama.cpp on loopback (SP1 setup: model-bench.yml)."""

    name = "local"

    def __init__(self, endpoint: str, model_id: str = "local-gguf"):
        self.endpoint = require_loopback(endpoint)
        self.model_id = model_id

    def answer(self, system: str, question: str) -> str:
        return ask_local(self.endpoint, system, question)


def require_loopback(endpoint: str) -> str:
    """Return `endpoint` if its host is loopback; raise ValueError otherwise. Fails closed on anything odd."""
    parts = urlsplit(endpoint)
    if parts.scheme not in {"http", "https"}:
        raise ValueError(f"endpoint {endpoint!r}: scheme must be http or https")
    host = parts.hostname
    if not host or host not in LOOPBACK_HOSTS:
        raise ValueError(f"endpoint {endpoint!r}: host {host!r} is not loopback; only Orbo's own on-device "
                         f"models on {sorted(LOOPBACK_HOSTS)} may be benchmarked until R15/ADR-018 are accepted")
    return endpoint


def make_adapter(kind: str, endpoint: str | None) -> Adapter:
    if kind == "scripted":
        return ScriptedOrboAdapter()
    if kind == "local":
        if not endpoint:
            raise ValueError("--adapter local needs --endpoint http://127.0.0.1:<port>/v1/chat/completions")
        return LocalLlamaAdapter(endpoint)
    raise ValueError(f"unknown adapter {kind!r}; allowed: scripted, local")
