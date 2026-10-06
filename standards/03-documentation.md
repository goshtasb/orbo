# S-03 — Documentation Standards

> **Scope**: documentation structure, co-location, Architecture Decision Records (ADRs), the No God Docs rule.

---

## 1. The No God Docs Rule

Documentation files stay within **200 lines**: a strong default and review trigger, not an absolute
ceiling (aligned with S-02 §3). Past it, split into focused sub-documents linked from a parent index.
Keep a doc longer only when splitting would fracture cohesive material, and say why at the top.

Why: short docs get read, have one clear owner, and stay accurate. A stale doc is worse than none.

---

## 2. Co-Location

Documentation lives **next to the code it describes**.

```
android/app/src/main/kotlin/com/orbo/features/<feature>/
  README.md        # Required: overview, usage, public API summary
  ARCHITECTURE.md  # Optional: decisions specific to this feature
brain/README.md    # Required: the brain's public API and data files
```

Project level:

```
/standards/            # Engineering standards (this directory)
/docs/adrs/            # Architecture Decision Records
/docs/architecture/    # System, network, security, flows (cross-cutting only)
/docs/ux/              # The approved UI/UX spec and screen inventory
/docs/runbooks/        # Release, incident and model-update runbooks
```

---

## 3. Module README Template

```markdown
# <Feature Name>

## Overview
One paragraph: what it does and why it exists.

## Usage
Its public API (`Api.kt`) with a short example.

## Key Components
Major internal parts and their responsibilities.

## Data Handled
What kid or parent data it touches, and where that data goes (required by S-05 §3; "none" is a valid answer).

## Dependencies
Shared modules and external packages.

## Related ADRs
Links.
```

Sections stay short; a section over 50 lines becomes its own sub-document.

---

## 4. Architecture Decision Records

ADRs capture the **why** behind significant decisions, in `/docs/adrs/`, numbered `ADR-001`, `ADR-002`…

Write one when choosing a framework, model, runtime or major dependency; defining a boundary or pattern;
making a hard-to-reverse decision; changing what data leaves the phone (always); or settling a disagreement.

```markdown
# ADR-<NNN>: <Title>
## Status        Accepted | Superseded by ADR-XXX | Deprecated
## Context       What prompted this decision?
## Decision      What we decided, and why.
## Consequences  Trade-offs: what gets easier or harder.
## Alternatives Considered
```

ADRs are **immutable** once accepted; a changed decision gets a new ADR that supersedes the old one.
Each stays under 150 lines.

---

## 5. Inline Comments

- Explain **why**, not what. No comments on self-explanatory code.
- `TODO(owner): …` for planned work. `HACK: …` for intentional workarounds, with the reason.
- Every place that handles kid data carries a one-line comment naming the S-05 rule it satisfies.

---

## 6. Maintenance

- Every PR that changes a feature reviews that feature's README.
- Stale docs are fixed or deleted in the same PR, never left to mislead.
- Code beats docs: when they disagree, the code is the fact and the disagreement is a finding to fix.

---

*Parent: [00-manifest.md](./00-manifest.md)*
