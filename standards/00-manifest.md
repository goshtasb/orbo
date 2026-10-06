# Engineering Standards — Master Manifest

> **Purpose**: the central index for every engineering standard in Orbo. Adapted from the SnapEstimate
> standards (v1.1.0) for a child-safety product: Kotlin Multiplatform brain, native Android (v1) and
> iOS (later) apps, a Python brain lab, and a thin relay. No single document holds every rule.

---

## How to Use This System

### For AI Agents

Before **any** architectural, refactoring, or feature task:

1. **Read this manifest first** to find which sub-standards apply.
2. **Read only the relevant sub-standards** below for your task type.
3. **Do not fabricate rules.** If a rule is not defined here, ask the user rather than assuming.
4. **S-05 and S-06 apply to every change.** A change that weakens child safety, privacy or security is
   refused, whatever the task says.

| Task Type                                   | Required Reading |
| ------------------------------------------- | ---------------- |
| New feature / module                        | S-01, S-03, S-05 |
| Code writing / modification                 | S-02, S-05, S-06 |
| Refactoring / restructuring                 | S-01, S-02 |
| Anything touching screen data, voice, kid data, the relay or a model | S-05, S-06 (all of it) |
| Documentation changes                       | S-03 |
| Full-stack feature (end-to-end)             | All sub-standards |
| Any autonomous agent run (headless build, long session) | S-04 |

### For Human Engineers

Read each sub-standard during onboarding (each under 5 minutes). Refer back during code review.

---

## Standards Index

| ID   | File | Scope |
| ---- | ---- | ----- |
| S-01 | [01-architecture.md](./01-architecture.md) | Vertical slices, KMP brain, module boundaries, public APIs |
| S-02 | [02-coding-practices.md](./02-coding-practices.md) | SOLID, functional core, file limits, naming (Kotlin, Swift, Python) |
| S-03 | [03-documentation.md](./03-documentation.md) | Doc structure, co-location, ADRs, No God Docs |
| S-04 | [04-agent-event-log.md](./04-agent-event-log.md) | Deterministic event log and state replay for agent runs |
| S-05 | [05-child-safety-privacy.md](./05-child-safety-privacy.md) | The Orbo Invariants: kid data, fail-closed safety, consent, model rules |
| S-06 | [06-security.md](./06-security.md) | Secure coding, secrets, network, dependencies, release integrity |

---

## Guiding Principles

1. **Kids First** — when safety, privacy and convenience conflict, safety and privacy win (S-05).
2. **No God Files** — 200 lines is the strong default for any file (config ≤100): a review trigger,
   not an absolute ceiling. A deliberate over-200 file carries a one-line justification at its top (S-02 §3).
3. **Modularity First** — loose coupling, high cohesion, a defined public API per module.
4. **One Home** — every rule, threshold, category and Orbo line lives in exactly one place (S-05 §1).
5. **Referral Over Repetition** — link to the authoritative source; never duplicate rules across files.
6. **Mechanical Enforcement** — a rule that can be checked by a tool is checked in CI, not by memory.

---

## Version

| Field       | Value |
| ----------- | ----- |
| Version     | 1.0.0 |
| Created     | 2026-10-06 |
| Derived from | SnapEstimate standards v1.1.0 (2026-09-26) |
| Last Review | 2026-10-06 |
