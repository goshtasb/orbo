# Training — Fine-Tuning, Conversion, Release

**Default is no training.** SP1 tests stock instruct models with our prompts and grammars. We fine-tune only a
model/job that misses an eval gate prompting can't fix, and record why in the ADR.

## 1. What we might train

| Job | Method | Trainable part | Data |
| --- | --- | --- | --- |
| Vision scoring | LoRA SFT on the language side; vision encoder + projector frozen | ~0.5–2% of params *est.* | `screens-v1` train split → target JSON |
| Answers (Orbo voice) | LoRA SFT | same | `asks-v1` + `conv-v1` train split; answers written/approved by humans |
| Answer safety | Not trained into the model | — | Handled by the deterministic gate |

Why LoRA: small adapters, cheap runs, base weights untouched (license clarity), easy rollback.
We do not do RL / preference training in v1.

## 2. Tooling (open source; licenses to verify from license text before first run)

| Tool | Use |
| --- | --- |
| PyTorch | Training runtime |
| Hugging Face Transformers + PEFT + TRL (`SFTTrainer`) | Load base, LoRA, supervised fine-tune |
| bitsandbytes | 4-bit QLoRA if memory-limited |
| llama.cpp `convert_hf_to_gguf.py` + `llama-quantize` | Export to GGUF, quantize |
| Weights & Biases **not used** (third-party); local TensorBoard / CSV logs only | Run tracking |

Training code: `brain-lab/train/` (to add), pinned `requirements-train.txt`, one config YAML per run.

## 3. Run recipe (starting values, tuned per run)

```yaml
base: Qwen/Qwen3-VL-2B-Instruct        # whichever SP1 picks; exact revision hash pinned
lora: { r: 16, alpha: 32, dropout: 0.05, targets: [q_proj, k_proj, v_proj, o_proj, gate_proj, up_proj, down_proj] }
optim: { lr: 1.0e-4, schedule: cosine, warmup_ratio: 0.03, epochs: 2, batch_eff: 32 }
precision: bf16
max_len: 2048
seed: 1234
eval_every: 200 steps on dev split   # never holdout
```

Loss on the assistant JSON only (prompt tokens masked). Early stop on dev-split category F1.

## 4. Pipeline

```mermaid
flowchart LR
  ds[(dataset version)] --> tr[LoRA SFT]
  base[(base weights @rev)] --> tr
  tr --> merge[merge adapter → fp16 HF]
  merge --> gguf[convert to GGUF + mmproj]
  gguf --> q[quantize Q4_K_M / Q5_K_M / Q8_0]
  q --> ev[eval: holdout, parity of parse, on-device bench]
  ev --> pick{gates met and no regression?}
  pick -- yes --> card[model card + ADR] --> rel[sign + publish]
  pick -- no --> back[fix data / params]
```

Quantization is part of the model: gates are measured on the **quantized** file the phone will run, not
the fp16 checkpoint.

## 5. Compute and cost *(est.)*

| Run | Hardware | Time | Cost |
| --- | --- | --- | --- |
| LoRA on 2B VLM, ~2k items × 2 epochs | 1× H100 80 GB (rented) | 1–2 h | ~$3–$6 |
| LoRA on 4B text model | 1× H100 | 1–2 h | ~$3–$6 |
| Teacher drafting (~3k items, 30B-class open model) | 1× H100 | 3–6 h | ~$5–$15 |
| Hyperparameter sweep (8 runs) | 1× H100 | 8–16 h | ~$15–$40 |

Rental price used: ~$1.4–$2.4 per H100-hour seen at GPU clouds in Oct 2026 web search (not a quote; check
on the day). Realistic v1 training budget: **under $150** including retries. No account is opened without
Ashkan's approval. A Mac with Apple silicon can run small LoRA experiments locally (slower, $0).

## 6. Reproducibility and provenance

Every run writes `brain-lab/runs/<run-id>/run.json`: base model id + revision, dataset version + manifest
hash, config, code git sha, library versions, seed, metrics, output file SHA-256. A model without a
`run.json` cannot be published (release check).

## 7. Release and registry

```text
models.orbo.app/<model-id>/<version>/
  model.gguf  mmproj.gguf  manifest.json  manifest.sig  card.md
manifest.json = { modelId, version, contracts, files:[{name, sha256, bytes}], inference:{…model-architecture §5},
                  minAppVersion, killSwitch:false, evalReport, license }
```

- Signing: Ed25519 key kept offline (hardware key or password manager), never in CI or the repo; public key
  pinned in the app. Key loss runbook: ship new app with new pinned key.
- Hosting: any static host with HTTPS (choice parked; no account yet). Served files are public; they contain
  no user data.
- Runbook: [model-update.md](../runbooks/model-update.md) (steps 1–6) applies unchanged.

## 8. What we will not do

- Train on any production data, parent feedback text, or kid content (there is none to collect).
- Distill from Claude or any provider whose terms forbid it.
- Ship a model whose license we haven't read in full, or a fine-tune of a non-commercial base.
