# ADR-011: The boundary check allows exactly the symbols a feature declares in its Api.kt

## Status
Accepted (Ashkan, 2026-10-06) on condition that the checker's self-tests run in CI: `scripts/test_check_standards.py`
runs in `.github/workflows/standards.yml` on every push and PR. CLAUDE.md requires an ADR for any change to
`scripts/check_standards.py`.

## Context
S-01 §2.2 says cross-feature use goes through the other feature's `Api.kt` and shows
`import com.orbo.features.lock.LockApi` as the good case. The checker's rule accepted only an import whose
symbol is literally named `Api` (`com.orbo.features.<f>.Api`), so the standard's own example, and the first
real cross-feature use (`handoff` reading `summary`'s `SummaryApi` and `SessionRecord`), failed the gate.

## Decision
`check_standards.py` parses each feature's `Api.kt` for its top-level declarations (`class`, `interface`,
`object`, `typealias`, `fun`, `val`) and allows a cross-feature import only when the imported symbol is one of
them. Anything else under `com.orbo.features.<other>.…` is still a violation. `Api.kt` therefore stays the one
public surface, now mechanically (S-01 §6), and types shared across features live in `Api.kt` or in `shared/`.

## Consequences
The rule matches the standard's text. A feature that wants to expose a type must declare it in `Api.kt`, which
keeps the public surface visible in one file. The checker does not resolve star imports (none are used; Detekt
can forbid them later).

## Alternatives Considered
Keep the literal `Api` rule and name every public object `Api` (unreadable, and still blocks shared types);
drop the mechanical check and rely on review (S-01 §6 wants it enforced).
