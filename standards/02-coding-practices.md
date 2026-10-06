# S-02 — Coding Practices

> **Scope**: SOLID, Functional Core / Imperative Shell, file-size limits, naming (Kotlin, Swift, Python),
> error handling and testing. Security-specific coding rules live in S-06.

---

## 1. SOLID Principles

- **SRP** — one reason to change per module, class or function. A screen that observes, decides and
  renders has three responsibilities and must be split.
- **OCP** — extend through composition and strategy (new `Detector`, new category data), not by editing
  working code.
- **LSP** — every implementation of an interface honors its full contract (e.g. every `Detector` returns
  scores in 0..1 for known category ids only).
- **ISP** — small, focused interfaces. Features depend on the narrow `Api.kt` they need.
- **DIP** — depend on abstractions; inject dependencies (constructor injection, Hilt on Android).

---

## 2. Functional Core, Imperative Shell

- **Core** (`brain/`): pure functions and immutable data. Scoring, combining, thresholds, decisions,
  summaries. Deterministic: same input, same output (randomness via an injected seed).
- **Shell** (`android/`, `ios/`, `relay/`): accessibility events, overlays, speech, network, storage.
  The shell gathers input, calls the core, and performs the effect.

```kotlin
// Core — pure, testable
fun decide(scores: Map<Category, Double>, band: AgeBand, policy: Policy): Decision = ...

// Shell — orchestrates I/O
class GuardianService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val snapshot = snapshotter.capture(event)          // I/O
        val decision = brain.decide(snapshot)               // core
        stepIn.perform(decision)                            // I/O
    }
}
```

---

## 3. File-Size Limits

| Asset Type    | Max Lines | Rationale |
| ------------- | --------- | --------- |
| Source file   | 200 | Cognitive load; fits on one screen |
| Documentation | 200 | Readability; focused scope |
| Test file     | 200 | One behavior cluster per file |
| Config file   | 100 | Minimal and declarative |

200 is a **strong default and review trigger, not an absolute ceiling.** Approaching 200 → extract a
module along a natural boundary. Never fracture cohesive logic just to hit the number. A file kept over
200 carries a one-line justification at its top. Over 200 without it fails `scripts/check_standards.py`.

---

## 4. Naming Conventions

### 4.1 General
- Descriptive names: `combineCategoryScores`, not `combScr`. No abbreviations except universal ones
  (`id`, `url`, `api`, `ui`).
- Booleans start with `is`, `has`, `should`, `can`: `isOrboModeActive`, `hasParentConsent`.
- Kid-facing copy never lives in code; it lives in the brain's data files (S-05 §1).

### 4.2 Casing

| Construct | Kotlin / Swift | Python (brain-lab) |
| --- | --- | --- |
| Variables, functions | camelCase `stepInLine` | snake_case `step_in_line` |
| Constants | UPPER_SNAKE_CASE `MAX_SESSION_MINUTES` | UPPER_SNAKE_CASE |
| Types, classes, enums | PascalCase `ScreenSnapshot` | PascalCase |
| Files | PascalCase per main type `GuardianService.kt` | snake_case `evaluate.py` |
| Packages / dirs | lowercase `features.guardian` / kebab-case dirs | snake_case |
| Category ids (data) | snake_case strings `stranger_contact` (one vocabulary everywhere) | same |

### 4.3 Function Naming
- Event handlers: `on` + event (`onExitRequested`) in Compose/SwiftUI; `handle` + noun + verb in services.
- Transformers: verb + noun (`formatSummary`, `parseScores`).
- Boolean getters: `is`/`has`/`can` + description.

---

## 5. Error Handling

- Handle errors at **system boundaries**: accessibility events, model runtime, speech, network, storage.
- **Fail closed** wherever safety depends on the result (S-05 §2): an exception in the guardian path
  returns the kid to an approved app; it never silently allows.
- Typed errors (sealed classes / enums), never raw strings.
- Log operation name and non-sensitive context only. Never log screen text, transcripts, questions or
  answers (S-05 §3).
- No empty catch blocks. No `!!` in Kotlin outside tests.

---

## 6. Testing Expectations

- **Unit tests** cover the brain completely: every category, band, threshold and fail-closed path.
- **Parity tests**: the KMP brain and the Python reference produce identical decisions on the eval set.
- **Integration tests** cover shells: lock escape attempts, overlay lifecycle, relay contract.
- **UI tests** verify behavior (a kid can't leave Orbo mode), not implementation details.
- Tests sit next to the code they test (`DecisionEngineTest.kt` beside `DecisionEngine.kt`).
- Every bug fix ships with a repro test using the defect's verbatim input.

---

*Parent: [00-manifest.md](./00-manifest.md)*
