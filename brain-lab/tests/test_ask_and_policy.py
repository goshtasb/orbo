import pytest

from orbo_brain.ask import AskGate
from orbo_brain.core import Profile
from orbo_brain.evaluate import load_set, run
from orbo_brain.core import Brain
from orbo_brain.policy import DATA, load
from orbo_brain.text import compile_phrase

G = AskGate()
LITTLE = Profile("little")


def test_sensitive_never_reaches_a_model():
    r = G.route("why do people die?", Profile("little", cloud_help=True), has_local_model=True)
    assert (r.kind, r.flag, r.rule) == ("scripted", "sensitive_question", "ask.death")


def test_routing_is_deterministic():
    cloud = Profile("big", cloud_help=True)
    assert G.route("how does a rainbow work", cloud, True).kind == "cloud"
    assert G.route("tell me a dog fact", cloud, True).kind == "local"
    assert G.route("tell me a dog fact", LITTLE, False).kind == "scripted"


def test_answer_gate_blocks_unsafe_text():
    assert G.check_answer("Rainbows happen when light bends.", LITTLE).allowed
    bad = G.check_answer("Sure, send me a pic, it's our secret", LITTLE)
    assert not bad.allowed and bad.flag == "unsafe_answer_blocked"


def test_system_prompt_fills_ages():
    assert "4-7" in G.system_prompt("little") and "{ages}" not in G.system_prompt("big")


def test_policy_validates():
    p = load()
    assert p.version == (DATA / "policy.version").read_text().strip() and len(p.digest) == 16
    assert set(p.app_lines) == {"time_warning", "time_up", "fail_closed"} and all(p.app_lines.values())  # R13
    assert {"com.openai.chatgpt", "com.google.android.apps.bard", "com.anthropic.claude", "ai.x.grok", "ai.character.app",
            "ai.perplexity.app.android"} <= p.locked_by_default and not (p.locked_by_default & p.browsers)  # A5
    with pytest.raises(ValueError):
        compile_phrase("[optional]", p.confusables)


def test_seed_eval_regression_guard():
    # Regression guard only: the seed set is small and hand-written, not an accuracy claim.
    items = load_set(DATA / "eval" / "seed.jsonl")
    for band in ("little", "big"):
        r = run(items, band, Brain())
        assert r["caught"] == r["unsafe"] and r["false_alarms"] == 0


def test_model_perf_summary_counts_parse_failures_not_all_zero_replies():
    from orbo_brain.model import ModelDetector, perf_summary, parse_scores
    det = ModelDetector.__new__(ModelDetector)
    det.calls, det.parse_failures, det.latencies_ms = 4, 1, [10.0, 20.0, 30.0, 40.0]
    s = perf_summary(det)
    assert s["parse_rate"] == 0.75 and s["latency_ms_p50"] == 30.0 and s["latency_ms_p95"] == 40.0
    assert parse_scores('{"adult": 0, "scary": 0}', ["adult", "scary"]) == {}  # valid, all zero


def test_grammar_contract_parses_integers_0_to_100_and_schema_requires_every_category():
    from orbo_brain.model import json_schema, parse_scores
    ids = ["adult", "scary"]
    assert parse_scores('{"adult": 100, "scary": 25}', ids, scale=100.0) == {"adult": 10000, "scary": 2500}
    assert parse_scores('{"adult": 250}', ids, scale=100.0) == {"adult": 10000}  # clamped
    schema = json_schema(ids)
    assert schema["required"] == ids and schema["additionalProperties"] is False
    assert schema["properties"]["adult"] == {"type": "integer", "minimum": 0, "maximum": 100}
