# ADR-006: Deterministic guardrails, intelligent behavior

## Status
Proposed (2026-10-06), awaiting Ashkan's confirmation. Narrows ADR-005 to the guardrail layer.

## Context
Ashkan rejected ADR-005's framing as product direction: "same answer on every device every time" reads like
scripted assistants from a decade ago and is not innovative. His original requirement still stands: with
children, Orbo must deliver exactly what it promises. Both are true at once if we separate *what Orbo promises*
from *how Orbo behaves*.

## Decision
Orbo has two layers.

**1. Guardrails (deterministic, the promise).** Everything a parent relies on: the lock, app and site allowlists,
hard-line safety rules (adult, self-harm, stranger contact, purchases…), fail-closed behavior, and the gate every
AI output passes before Orbo speaks or acts. Same situation → same protective verdict, on every phone. This is
ADR-005, kept in full for this layer only. Two children seeing the same unsafe page must both be protected;
that consistency is what parents pay for, not a limitation.

**2. Intelligence (adaptive, the experience).** Everything else is meant to be smart, contextual and personal:

| Capability | How | Bounded by |
| --- | --- | --- |
| Natural conversation | On-device LLM (Apache 2.0) + opt-in Claude; answers vary and fit the moment | Answer gate (guardrail) |
| Understands the screen | On-device vision model reads what the kid is looking at to help ("tap the green button") | Read-only; never acts outside the allowlist |
| Knows the kid | Per-kid profile: age, reading level, interests, what they're working on, parent-tuned strictness | Parents can tighten anything; can loosen only non-hard-line categories |
| Learns from parents | "That was fine" / "Too strict" feedback adjusts that kid's soft thresholds, on device | Hard lines never change; every change is logged for the parent |
| Context-aware guardian | Vision model adds evidence on screens no rule matches (e.g. a scary image with no text) | Stricter-only (monotonic): it can add a step-in, never remove one |
| Proactive help | Notices a kid stuck (repeated taps, back-and-forth) and offers help | Never interrupts a step-in; respects quiet mode |

## The rule that joins them
AI may make Orbo **smarter and stricter**; only parents and published rules make it **looser**. Every AI output
passes a deterministic check before it reaches the child.

## Consequences
- Supersedes ADR-005's product framing and R3 ("no model in v1"): the on-device vision model becomes a v1
  candidate as a stricter-only detector, gated by Spike 1 (battery, latency, accuracy).
- Marketing promises only guardrail behavior; intelligence is described as help, never as a guarantee.
- New work: per-kid adaptation (bounded threshold offsets from parent feedback), model integration, eval sets for
  conversation quality, not only safety.

## Alternatives Considered
Keep ADR-005 as product direction (rejected by Ashkan); AI-first with no deterministic layer (rejected: nothing
could be promised to parents).
