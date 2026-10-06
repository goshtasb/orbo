# ADR-005: The brain is a deterministic engine

## Status
Accepted (2026-10-06, Ashkan: "This needs to be a deterministic engine, not a probabilistic guessing tool.")

## Context
Orbo makes promises to parents about children. A promise is only as good as the mechanism behind it.
Statistical models give different answers on different devices, model builds and inputs that differ by one
character, and they can't explain themselves. The engine that decides must not.

## Decision
The brain's decision path is deterministic, total and explainable:

1. **Same inputs → same output, everywhere.** Inputs are (policy version, kid profile, snapshot, session event
   index). No randomness, no clock reads, no device-dependent math inside the brain.
2. **Integer arithmetic only.** Scores are basis points (0–10,000). Evidence combines with an integer
   formula with defined rounding, identical in Kotlin (JVM/Native) and Python.
3. **Fixed text normalization** before matching (ASCII case-fold, whitespace collapse, defined truncation).
4. **Restricted regex dialect** that behaves identically on every platform; the policy generator rejects
   anything outside it.
5. **Policy is data, compiled into code** with a version; every decision carries the policy version and the
   rule ids that fired (explainability).
6. **Total and fail-closed:** every input yields a decision; any internal error yields a step-in.
7. **Monotonic:** a detector can only add evidence. Nothing can lower a decision the rules made.
8. **Statistical models are not part of the guarantee.** If a model is ever added, it may only make Orbo
   stricter, never looser, and parents are never promised anything that depends on it.
9. **Golden tests:** the Python reference generates expected decisions for every eval item; the Kotlin brain
   must reproduce them byte for byte.

## What we promise parents (guarantee tiers)

| Tier | Promise | Mechanism |
| --- | --- | --- |
| A — Absolute | Only approved apps open; messages, payments, settings stay locked; exit needs the parent | OS lock (launcher, pinning, DND) + allowlist; tested by the lock-escape suite |
| B — Deterministic rules | Every screen that matches a published rule triggers the same step-in, every time | Rule engine + versioned policy |
| C — Not promised | Unknown unsafe content that no rule matches | No engine can guarantee this; it is never marketed as caught |

The strongest product posture follows: for sites and apps, **default deny** (allowlists) moves risk from tier C
to tier A.

## Consequences
Coverage depends on the rules and allowlists we write, so building and testing them is real, ongoing work.
In return, every decision is reproducible, auditable and identical on Android and iOS.

## Alternatives Considered
Model-first classification (rejected: non-deterministic, unexplainable); rules plus model with averaging
(rejected: a model could lower a rule's decision).
