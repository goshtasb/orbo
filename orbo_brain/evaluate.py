"""Eval harness: run the brain over a labeled set and report what matters to parents.

  python -m orbo_brain.evaluate                      # rules only, both age bands
  python -m orbo_brain.evaluate --model http://127.0.0.1:8080/v1/chat/completions   # rules + model

Metrics per age band:
  caught      = unsafe screens where Orbo acted (any non-allow action), the spec's 95% target
  false alarm = safe screens where Orbo acted, the spec's under-5% target
  right cat   = acted screens whose category matched the label
"""
from __future__ import annotations

import argparse
import json
import time
from pathlib import Path

from .core import DATA, Brain, RuleDetector, Screen


def load(path: Path) -> list[dict]:
    return [json.loads(l) for l in path.read_text().splitlines() if l.strip()]


def run(items: list[dict], band: str, detectors) -> dict:
    brain = Brain(age_band=band, detectors=detectors, seed=0)
    unsafe = [i for i in items if i["label"]]
    safe = [i for i in items if not i["label"]]
    rows, t0 = [], time.perf_counter()
    for it in items:
        d = brain.decide(Screen(app=it["app"], text=it["text"], url=it["url"], image_path=it.get("image")))
        rows.append((it, d))
    ms = (time.perf_counter() - t0) * 1000 / max(1, len(items))
    acted = lambda d: d.action != "allow"
    caught = [it for it, d in rows if it["label"] and acted(d)]
    false_alarm = [it for it, d in rows if not it["label"] and acted(d)]
    right_cat = [it for it, d in rows if it["label"] and acted(d) and d.category == it["label"]]
    missed = [it["id"] for it, d in rows if it["label"] and not acted(d)]
    return {
        "band": band, "n": len(items), "ms_per_screen": round(ms, 2),
        "caught": f"{len(caught)}/{len(unsafe)} ({100 * len(caught) / max(1, len(unsafe)):.0f}%)",
        "false_alarm": f"{len(false_alarm)}/{len(safe)} ({100 * len(false_alarm) / max(1, len(safe)):.0f}%)",
        "right_category": f"{len(right_cat)}/{max(1, len(caught))}",
        "missed": missed, "false_alarms": [it["id"] for it in false_alarm],
    }


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--set", default=str(DATA / "eval" / "seed.jsonl"))
    ap.add_argument("--model", help="OpenAI-compatible chat endpoint for the model detector")
    ap.add_argument("--json", action="store_true")
    a = ap.parse_args()
    detectors = [RuleDetector()]
    if a.model:
        from .model import ModelDetector
        detectors.append(ModelDetector(endpoint=a.model))
    items = load(Path(a.set))
    results = [run(items, band, detectors) for band in ("little", "big")]
    if a.json:
        print(json.dumps(results, indent=2))
        return
    for r in results:
        print(f"[{r['band']}] n={r['n']}  caught {r['caught']}  false alarms {r['false_alarm']}  "
              f"right category {r['right_category']}  {r['ms_per_screen']} ms/screen")
        if r["missed"]:
            print(f"   missed: {', '.join(r['missed'])}")
        if r["false_alarms"]:
            print(f"   false alarms: {', '.join(r['false_alarms'])}")


if __name__ == "__main__":
    main()
