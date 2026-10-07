#!/usr/bin/env python3
"""SP1 perf probe for Sentinel's example encoder all-MiniLM-L6-v2 (A4): size, load, latency, peak RSS. ONNX Runtime, CPU.

  python tools/bench_embed.py --file onnx/model.onnx
  python tools/bench_embed.py --file onnx/model_quint8_avx2.onnx

Hand-written seed texts are latency probes only (data-pipeline.md §10). Embeddings are not saved.
"""
from __future__ import annotations

import argparse
import json
import resource
import time
from pathlib import Path

import numpy as np
import onnxruntime as ort
from huggingface_hub import snapshot_download
from tokenizers import Tokenizer


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--repo", default="sentence-transformers/all-MiniLM-L6-v2")
    ap.add_argument("--file", default="onnx/model.onnx")
    ap.add_argument("--texts", default="data/eval/seed.jsonl")
    a = ap.parse_args()
    local = Path(snapshot_download(a.repo, allow_patterns=[a.file, "tokenizer.json", "config.json"], local_dir="embed_model"))
    tok = Tokenizer.from_file(str(local / "tokenizer.json"))
    tok.enable_truncation(256)
    path = local / a.file
    t0 = time.perf_counter()
    sess = ort.InferenceSession(str(path), providers=["CPUExecutionProvider"])
    load_ms = (time.perf_counter() - t0) * 1000
    names = [i.name for i in sess.get_inputs()]
    texts = [json.loads(l)["text"] for l in Path(a.texts).read_text().splitlines() if l.strip()]
    lat, dims = [], set()
    for text in texts:
        enc = tok.encode(text)
        feed = {"input_ids": np.array([enc.ids], dtype=np.int64), "attention_mask": np.array([enc.attention_mask], dtype=np.int64)}
        if "token_type_ids" in names:
            feed["token_type_ids"] = np.zeros_like(feed["input_ids"])
        t1 = time.perf_counter()
        out = sess.run(None, feed)[0]  # token embeddings
        mask = feed["attention_mask"][..., None].astype(np.float32)
        emb = (out * mask).sum(1) / np.maximum(mask.sum(1), 1e-9)  # mean pooling, as sentence-transformers does
        lat.append((time.perf_counter() - t1) * 1000)
        dims.add(int(emb.shape[-1]))
    lat.sort()
    pct = lambda p: round(lat[min(len(lat) - 1, int(p * len(lat)))], 2)
    print(json.dumps({
        "repo": a.repo, "file": a.file, "model_size_mb": round(path.stat().st_size / 1e6, 1), "inputs": len(texts),
        "load_ms": round(load_ms), "latency_ms_p50": pct(0.5), "latency_ms_p95": pct(0.95), "latency_ms_max": pct(1.0),
        "embedding_dims": sorted(dims), "peak_rss_mb": round(resource.getrusage(resource.RUSAGE_SELF).ru_maxrss / 1024),
        "note": "latency probes only; no accuracy on hand-written items (data-pipeline.md §10)",
    }))


if __name__ == "__main__":
    main()
