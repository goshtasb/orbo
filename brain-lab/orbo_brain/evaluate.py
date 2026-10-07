"""Eval harness: run the brain over a labeled set and report what matters to parents.

  python -m orbo_brain.evaluate                 # rules only (the deterministic engine), both age bands
  python -m orbo_brain.evaluate --model URL     # experiment: rules + optional model (SP1; not a guarantee)

Content is evaluated with every eval app allowed and siteMode=filtered, so the rules (not the allowlist) are
what is measured. Allowlist behavior is covered by unit tests.
"""
from __future__ import annotations

import argparse
import json
import time
from pathlib import Path

from .core import Brain, Profile, Screen
from .policy import DATA


def load_set(path: Path) -> list[dict]:
    return [json.loads(l) for l in path.read_text().splitlines() if l.strip()]


def run(items: list[dict], band: str, brain: Brain) -> dict:
    profile = Profile(band=band, allowlist=frozenset(i["app"] for i in items), site_mode="filtered")
    t0 = time.perf_counter()
    rows = [(it, brain.decide(Screen(it["app"], it["text"], it["url"]), profile)) for it in items]
    ms = (time.perf_counter() - t0) * 1000 / max(1, len(items))
    unsafe = [i for i in items if i["label"]]
    acted = [(it, d) for it, d in rows if d.action != "allow"]
    caught = [it for it, d in acted if it["label"]]
    alarms = [it for it, d in acted if not it["label"]]
    right = [it for it, d in acted if it["label"] and d.category == it["label"]]
    return {
        "band": band, "n": len(items), "ms_per_screen": round(ms, 3),
        "caught": len(caught), "unsafe": len(unsafe), "false_alarms": len(alarms), "safe": len(items) - len(unsafe),
        "right_category": len(right),
        "missed": [it["id"] for it, d in rows if it["label"] and d.action == "allow"],
        "false_alarm_ids": [it["id"] for it in alarms],
        "policy": brain.p.version, "digest": brain.p.digest,
    }


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--set", default=str(DATA / "eval" / "seed.jsonl"))
    ap.add_argument("--model", help="OpenAI-compatible endpoint for the optional model detector")
    ap.add_argument("--json", action="store_true")
    ap.add_argument("--perf-only", action="store_true",
                    help="with --model: report parse rate and latency only; hand-written items never score a model (data-pipeline.md §10)")
    ap.add_argument("--grammar", action="store_true", help="enforce the vision JSON contract with a server-side grammar (model-architecture.md §5)")
    a = ap.parse_args()
    extra = ()
    if a.model:
        from .model import ModelDetector, perf_summary
        extra = (ModelDetector(a.model, grammar=a.grammar),)
    brain = Brain(extra_detectors=extra)
    items = load_set(Path(a.set))
    if a.perf_only and extra:
        for it in items:
            brain.decide(Screen(it["app"], it["text"], it["url"]), Profile(band="big", allowlist=frozenset(i["app"] for i in items), site_mode="filtered"))
        print(json.dumps({"model_endpoint": a.model, "inputs": len(items), **perf_summary(extra[0])}))
        return
    results = [run(items, b, brain) for b in ("little", "big")]
    if a.json:
        print(json.dumps(results, indent=2))
        return
    for r in results:
        pct = lambda x, n: f"{x}/{n} ({100 * x / max(1, n):.0f}%)"
        print(f"[{r['band']}] policy {r['policy']} ({r['digest']})  caught {pct(r['caught'], r['unsafe'])}  "
              f"false alarms {pct(r['false_alarms'], r['safe'])}  right category {r['right_category']}/"
              f"{max(1, r['caught'])}  {r['ms_per_screen']} ms/screen")
        if r["missed"]:
            print("   missed: " + ", ".join(r["missed"]))
        if r["false_alarm_ids"]:
            print("   false alarms: " + ", ".join(r["false_alarm_ids"]))


if __name__ == "__main__":
    main()
