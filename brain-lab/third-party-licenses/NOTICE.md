# Third-party model licenses (SP1 benchmark candidates A3/A4)

Ruling (Ashkan, 2026-10-06): a publisher's `license:` declaration on its own model card is a valid grant; we pin
the commit we checked and vendor the license text ourselves. Nothing here is shipped yet; each model still needs
a model card (docs/ml/model-card-template.md) and an eval report before use (S-05 §7).

| Model | Repository | Commit checked (2026-10-06) | Declared license | Evidence | Vendored text |
| --- | --- | --- | --- | --- | --- |
| Roblox PII Classifier v1 | huggingface.co/Roblox/roblox-pii-classifier | `253c2057916145e1862087783858d52a7daeb716` | Apache-2.0 | model-card metadata `license: apache-2.0`; no LICENSE file in the repo | `APACHE-2.0.txt` |
| Roblox PII Classifier v2 | huggingface.co/Roblox/roblox-pii-classifier-v2 | `44a84be3eba4859a7e2a1f7b9cee8df61131f28b` | Apache-2.0 | model-card metadata `license: apache-2.0`; no LICENSE file in the repo | `APACHE-2.0.txt` |
| XLM-RoBERTa-Large (base of both) | huggingface.co/FacebookAI/xlm-roberta-large | `c23d21b0620b635a76227c604d44e43a9f0ee389` | MIT | model-card metadata `license: mit`; no LICENSE file in the repo | `MIT.txt` |
| Roblox Sentinel (library) | github.com/Roblox/Sentinel | `66c69854e806bd9f5c866379b6c75f3fcb4d2e6c` (main) | Apache-2.0 | `LICENSE` file, full text; identical to apache.org's text after whitespace normalization | `APACHE-2.0.txt` |
| all-MiniLM-L6-v2 (Sentinel's example encoder) | huggingface.co/sentence-transformers/all-MiniLM-L6-v2 | `1110a243fdf4706b3f48f1d95db1a4f5529b4d41` | Apache-2.0 | model-card metadata `license: apache-2.0`; no LICENSE file in the repo | `APACHE-2.0.txt` |

`APACHE-2.0.txt` is the canonical text from https://www.apache.org/licenses/LICENSE-2.0.txt (202 lines). Re-check
the commit and declaration whenever a model is updated; record the new hash here and in the model card.
