# S-01 — Architecture Standards

> **Scope**: module boundaries, vertical slices, the shared brain, and public API contracts.
> System-level diagrams live in [docs/architecture](../docs/architecture/README.md).

---

## 1. Pattern: Vertical Slices around a Shared Brain

Orbo has one **brain** shared by every platform and thin **platform shells** around it.

```
orbo/
  brain/          # Kotlin Multiplatform: the ONLY home of safety logic (Android + iOS)
  android/        # Android app: vertical feature slices + platform adapters
  ios/            # iOS app (later): same slices, Swift
  relay/          # Thin cloud relay for opt-in Claude calls (no kid data at rest)
  brain-lab/      # Python: eval, data tooling, model benchmarks. Never shipped to phones.
  standards/  docs/  scripts/
```

- The **brain** is a functional core (S-02 §2): pure Kotlin, no Android or iOS imports, no I/O.
  It takes a screen snapshot or a question and returns a decision. Platforms feed it and act on it.
- The Python brain-lab is the **reference and eval harness**. The KMP brain must pass the same eval set;
  when they disagree, the eval set decides and the disagreement is a bug.

### Android feature slices (reference)

```
android/app/src/main/kotlin/com/orbo/
  features/
    <feature-name>/
      ui/          # Compose screens and components for this feature
      state/       # ViewModels / state holders
      platform/    # Android adapters this feature owns (services, intents)
      Api.kt       # Public API: the ONLY file other features may use
      README.md
  shared/          # Design system, DI, logging (promotion rule §3)
```

v1 features: `handoff` (start / exit Orbo mode), `lock` (launcher, allowlist, DND), `overlay` (floating
Orbo), `ask` (talk to Orbo), `guardian` (screen observation → brain → step-in), `summary` (parent summary),
`setup` (onboarding, consent, profiles).

---

## 2. Module Boundary Rules

### Rule 2.1 — Self-Contained Features
A feature holds everything it needs: UI, state, platform adapters. Shared infrastructure (design system,
DI, logging, the brain binding) lives in `shared/`, never inside a feature.

### Rule 2.2 — No Cross-Feature Imports
A feature never imports another feature's internals. Communication goes through the other feature's
`Api.kt` or a shared event bus. Kotlin `internal` visibility plus a Konsist/Detekt boundary rule enforce it.

```kotlin
// BAD — reaching into another feature
import com.orbo.features.lock.platform.LauncherController
// GOOD — through the public API
import com.orbo.features.lock.LockApi
```

### Rule 2.3 — Public API via `Api.kt`
`Api.kt` exposes only what other modules may use. Everything else is `internal` or `private`.

### Rule 2.4 — The Brain Boundary
Only `shared/brain/` calls the brain. Features ask `shared/brain` for decisions; they never re-implement
a threshold, category, keyword or Orbo line (S-05 §1, One Home).

---

## 3. Shared Infrastructure and the Promotion Rule

Code starts inside a feature. It moves to `shared/` only when a **third** feature needs it.

---

## 4. Dependency Direction

```
feature A  -->  shared/  -->  brain/
feature A  -/-> feature B        (PROHIBITED)
brain/     -/-> anything platform (PROHIBITED: the brain imports nothing from android/ or ios/)
```

---

## 5. Process and Trust Boundaries

| Boundary | Rule |
| --- | --- |
| Phone ↔ relay | The only network path that carries any kid-related text; see S-06 §4 |
| Brain ↔ model runtime | Through one interface (`Detector`); swapping models never touches features |
| Accessibility service ↔ app | Screen text is passed in memory to the brain and dropped; never written |

---

## 6. Enforcement

- Detekt + Konsist rules fail CI on cross-feature imports and on platform imports inside `brain/`.
- `scripts/check_standards.py` fails CI on file-size and boundary violations it can detect: a cross-feature
  import passes only if the symbol is declared in that feature's `Api.kt` (ADR-011).
- Code review checks that new cross-feature use goes through `Api.kt`.

---

*Parent: [00-manifest.md](./00-manifest.md)*
