# Brain (Kotlin Multiplatform)

## Overview
The deterministic safety engine shared by Android and iOS (ADR-002, ADR-005). Given a screen snapshot and a
kid profile, it returns the same decision on every device, every time, with the rule ids that caused it.
Algorithm: [docs/contracts/brain-algorithm.md](../docs/contracts/brain-algorithm.md).

## Usage
```kotlin
val brain = Brain()                                     // uses Policy.current (compiled-in policy)
val profile = Profile("little", allowlist = setOf("com.kids.drawing"), siteMode = "allowlist")
val session = Session()
val d = brain.decide(Screen(app, visibleText, url), profile, session.eventIndex, returnApp = "Drawing")
session.record(screen, d)                               // counts and categories only
if (d.action != "allow") showStepIn(d.line)             // the shell acts; the brain only decides

val gate = AskGate(brain)
val route = gate.route(question, profile, hasLocalModel = true, eventIndex = session.eventIndex)
val check = gate.checkAnswer(answerFromModel, profile)  // speak check.text, never the raw answer
```

## Key Components
| File | Responsibility |
| --- | --- |
| `Text.kt` | Normalize, tokenize, phrase DSL compile and match, host parsing |
| `Policy.kt` | Validated policy compiled from generated data |
| `Brain.kt` | Scores (integer basis points), decision, fail-closed wrapper |
| `AskGate.kt` | Sensitive-question routing and the answer gate |
| `Session.kt` | Parent summary text (no screen content) |
| `generated/` | `GeneratedPolicy.kt` from `brain-lab/data` — never edit; run `scripts/gen_brain.py` |

## Data Handled
Screen text, URLs, questions and answers pass through in memory only; nothing is stored or sent (S-05 §3).
`Session` keeps actions, categories and app ids only.

## Tests
- `BrainTest`: determinism, default deny, fail closed, line rotation, summary privacy.
- `GoldenParityTest`: reproduces every decision of the Python reference (`scripts/fixtures.py`) exactly.
- Run: `./gradlew :brain:jvmTest` (CI also runs `scripts/gen_brain.py --check`).

## Dependencies
Kotlin stdlib only. `kotlin-test` for tests.

## Related ADRs
ADR-002 (KMP brain), ADR-003 (on-device model, optional), ADR-005 (deterministic engine).
