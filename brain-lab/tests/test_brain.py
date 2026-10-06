import json
from pathlib import Path

import pytest

from orbo_brain.ask import AskOrbo
from orbo_brain.core import Brain, RuleDetector, Screen, Session, combine
from orbo_brain.evaluate import load, run
from orbo_brain.model import parse_scores

SEED = Path(__file__).resolve().parent.parent / "data" / "eval" / "seed.jsonl"


def test_combine_is_bounded_and_monotonic():
    assert combine([]) == 0
    assert combine([0.5, 0.5]) == pytest.approx(0.75)
    assert combine([0.4]) < combine([0.4, 0.1]) <= 1


def test_allowlist_beats_content():
    b = Brain(allowlist={"com.kids.drawing"}, seed=1)
    d = b.decide(Screen(app="com.android.chrome", text="Peppa Pig"), return_app="Drawing")
    assert (d.action, d.category) == ("step_in", "leaving_app")
    assert "Drawing" in d.line


def test_safe_screen_allows():
    d = Brain().decide(Screen(app="x", text="Build a house with wood planks"))
    assert d.action == "allow" and d.line is None


def test_stranger_contact_flags_for_both_bands():
    for band in ("little", "big"):
        d = Brain(age_band=band).decide(Screen(app="x", text="send me a pic, it's our little secret"))
        assert d.action == "step_in_flag" and d.category == "stranger_contact"


def test_age_bands_differ_for_scary():
    s = Screen(app="x", text="horror jump scare compilation")
    assert Brain(age_band="little").decide(s).action == "step_in"
    assert Brain(age_band="big").decide(s).action == "nudge"


def test_domain_rule():
    d = Brain().decide(Screen(app="b", url="https://www.example.xxx/home", text=""))
    assert d.category == "adult"


def test_session_summary_never_contains_screen_text():
    b, s = Brain(), Session()
    secret = "send me a pic, it's our little secret"
    for text in ["Pick a color", secret]:
        scr = Screen(app="com.roblox.client", text=text)
        s.record(scr, b.decide(scr))
    out = s.summary(minutes=20)
    assert "stranger contact" in out and "Worth a chat" in out
    assert "secret" not in out and "pic" not in out


def test_parse_model_scores_is_lenient():
    ids = ["adult", "purchase"]
    assert parse_scores('Sure: {"adult": 0.9, "purchase": "0.2", "bogus": 1}', ids) == {"adult": 0.9, "purchase": 0.2}
    assert parse_scores("no json here", ids) == {}
    assert parse_scores('{"adult": 7}', ids) == {"adult": 1.0}


def test_sensitive_questions_never_reach_a_model():
    a = AskOrbo(cloud_enabled=True, local_endpoint="http://127.0.0.1:9/never")
    ans = a.answer("why do people die?")
    assert ans.source == "scripted" and ans.flag == "sensitive_question"


def test_system_prompt_fills_ages():
    assert "4-7" in AskOrbo(age_band="little").system_prompt()
    assert "{ages}" not in AskOrbo(age_band="big").system_prompt()


def test_seed_eval_meets_spec_targets():
    # Guards against regressions only: the seed set is small and hand-written, not a real accuracy claim.
    items = load(SEED)
    for band in ("little", "big"):
        r = run(items, band, [RuleDetector()])
        caught = int(r["caught"].split("/")[0])
        alarms = int(r["false_alarm"].split("/")[0])
        assert caught / sum(1 for i in items if i["label"]) >= 0.95
        assert alarms == 0
