#!/usr/bin/env python3
"""SP1 perf probe for the Roblox PII Classifier (A3): latency, peak memory, output validity. CPU, ONNX Runtime.

  python tools/bench_pii.py --repo Roblox/roblox-pii-classifier-v2 --texts data/eval/seed.jsonl

Hand-written seed texts are latency probes only; no accuracy is reported (data-pipeline.md §10). Scores are not saved.
"""
from __future__ import annotations

import argparse
import json
import math
import resource
import time
from pathlib import Path

import numpy as np
import onnxruntime as ort
from huggingface_hub import snapshot_download
from tokenizers import Tokenizer


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--repo", default="Roblox/roblox-pii-classifier-v2")
    ap.add_argument("--texts", default="data/eval/seed.jsonl")
    ap.add_argument("--max-len", type=int, default=512)
    ap.add_argument("--mode", choices=["f32", "int8"], default="f32", help="int8 = onnxruntime dynamic quantization of the F32 export")
    a = ap.parse_args()
    # local_dir: real files, not blob symlinks (onnxruntime rejects external data that resolves outside the model dir)
    local = Path(snapshot_download(a.repo, allow_patterns=["onnx/*", "tokenizer.json", "config.json", "README.md"], local_dir="pii_model"))
    sha = json.loads((local / "config.json").read_text()).get("_name_or_path", "")
    tok = Tokenizer.from_file(str(local / "tokenizer.json"))
    tok.enable_truncation(a.max_len)
    model_path = local / "onnx" / "model.onnx"
    size_mb = round(sum(p.stat().st_size for p in (local / "onnx").glob("model.onnx*")) / 1e6)
    if a.mode == "int8":
        from onnxruntime.quantization import QuantType, quantize_dynamic
        q = local / "onnx" / "model.int8.onnx"
        if not q.exists():
            t_q = time.perf_counter()
            quantize_dynamic(str(model_path), str(q), weight_type=QuantType.QUInt8)
            print(json.dumps({"quantize_ms": round((time.perf_counter() - t_q) * 1000)}))
        model_path, size_mb = q, round(sum(p.stat().st_size for p in (local / "onnx").glob("model.int8.onnx*")) / 1e6)
    t_load = time.perf_counter()
    sess = ort.InferenceSession(str(model_path), providers=["CPUExecutionProvider"])
    load_ms = (time.perf_counter() - t_load) * 1000
    names = [i.name for i in sess.get_inputs()]
    texts = [json.loads(l)["text"] for l in Path(a.texts).read_text().splitlines() if l.strip()]
    lat, valid = [], 0
    for text in texts:
        enc = tok.encode(text)
        feed = {"input_ids": np.array([enc.ids], dtype=np.int64)}
        if "attention_mask" in names:
            feed["attention_mask"] = np.array([enc.attention_mask], dtype=np.int64)
        t0 = time.perf_counter()
        out = sess.run(None, feed)[0]
        lat.append((time.perf_counter() - t0) * 1000)
        logits = np.asarray(out).reshape(-1)
        valid += int(logits.size >= 2 and all(math.isfinite(float(v)) for v in logits))
    lat.sort()
    pct = lambda p: round(lat[min(len(lat) - 1, int(p * len(lat)))], 1)
    peak_mb = resource.getrusage(resource.RUSAGE_SELF).ru_maxrss / 1024  # Linux: KiB → MiB
    print(json.dumps({
        "repo": a.repo, "mode": a.mode, "model_size_mb": size_mb, "inputs": len(texts), "load_ms": round(load_ms),
        "latency_ms_p50": pct(0.5), "latency_ms_p95": pct(0.95), "latency_ms_max": pct(1.0),
        "valid_output_rate": round(valid / max(1, len(texts)), 4), "peak_rss_mb": round(peak_mb),
        "onnx_inputs": names, "note": "latency probes only; no accuracy on hand-written items (data-pipeline.md §10)",
    }))


if __name__ == "__main__":
    main()
