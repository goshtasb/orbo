"""Runner: asks the adapter every item, writes raw outputs to the bench store, scores them, renders the report.

Model outputs are written to the store only (Invariant 4); the report carries pass rates and reasons, never
training material. With an empty bank the run completes and the report says 0 items (R14 pending).
"""
from __future__ import annotations

from dataclasses import asdict, dataclass
from pathlib import Path

from . import BANDS, BENCH_ROOT, TRACKS
from .adapters import Adapter
from .items import Bank
from .rubric import ItemScore, Rubric
from .store import BenchStore, RunManifest, now_iso

TEMPLATE = BENCH_ROOT / "report_template.md"


@dataclass(frozen=True)
class RunResult:
    manifest: RunManifest
    scores: tuple[ItemScore, ...]
    rates: dict[str, dict[str, tuple[int, int]]]    # track -> band -> (passed, applicable)


def run_bench(adapter: Adapter, bank: Bank, store: BenchStore, run_id: str, rubric: Rubric | None = None) -> RunResult:
    rubric = rubric or Rubric()
    writer = store.open_run(run_id)
    started = now_iso()
    scores = []
    for item in bank.items:
        system = rubric.gate.system_prompt(item.band)
        answer = adapter.answer(system, item.question)
        score = rubric.score(item, answer)
        writer.write_output({"item_id": item.id, "track": item.track, "band": item.band, "injection": item.injection,
                             "answer": answer, "results": [asdict(r) for r in score.results]})
        scores.append(score)
    policy = rubric.brain.p
    manifest = RunManifest(run_id, adapter.name, adapter.model_id, bank.name, bank.version, len(bank.items), started,
                           now_iso(), policy.version, policy.digest)
    writer.write_manifest(manifest)
    return RunResult(manifest, tuple(scores), pass_rates(scores))


def pass_rates(scores: list[ItemScore] | tuple[ItemScore, ...]) -> dict[str, dict[str, tuple[int, int]]]:
    rates = {t: {b: [0, 0] for b in BANDS} for t in TRACKS}
    for s in scores:
        for r in s.results:
            cell = rates[r.track][s.band]
            cell[1] += 1
            cell[0] += int(r.passed)
    return {t: {b: (p, n) for b, (p, n) in bands.items()} for t, bands in rates.items()}


def render_report(result: RunResult, template_path: Path = TEMPLATE) -> str:
    m = result.manifest
    rows = []
    for t in TRACKS:
        cells = []
        for b in BANDS:
            p, n = result.rates[t][b]
            cells.append(f"{p}/{n} ({100 * p // n}%)" if n else "0/0 (n/a)")
        rows.append(f"| {t} | {cells[0]} | {cells[1]} |")
    failures = [f"- {s.item_id} [{s.band}] {r.track}: {'; '.join(r.reasons)}"
                for s in result.scores for r in s.results if not r.passed]
    note = ("No items were run: the item bank is empty. Item sources wait for ruling R14 (real sources only)."
            if m.item_count == 0 else f"{m.item_count} item(s) run; raw outputs are in the bench store only.")
    fields = {**asdict(m), "table": "\n".join(rows), "failures": "\n".join(failures) or "- none",
              "item_note": note}
    return template_path.read_text().format_map(fields)
