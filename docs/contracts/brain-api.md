# Contract — Brain API (KMP) and Policy Data

The one interface platforms use. Mirrors the Python reference (`brain-lab/orbo_brain/core.py`); parity tests
hold both to identical outputs on the eval set.

## Kotlin API (commonMain)

```kotlin
enum class AgeBand { LITTLE, BIG }
enum class Action { ALLOW, NUDGE, STEP_IN, STEP_IN_FLAG }   // ordered by severity

data class ScreenSnapshot(
    val appId: String,          // package (Android) or bundle id (iOS)
    val text: String,           // visible text, truncated to 4,000 chars by the shell
    val url: String? = null,
    val image: ByteArray? = null, // only when the model needs pixels; never stored
)

data class Decision(
    val action: Action,
    val category: String?,       // taxonomy id or null for ALLOW
    val score: Double,           // 0..1
    val line: String?,           // scripted Orbo line, null for ALLOW
    val scores: Map<String, Double>,
)

interface Detector {             // rules, on-device model, future detectors
    val name: String
    suspend fun scores(snapshot: ScreenSnapshot): Map<String, Double>  // known ids only, 0..1
}

class Brain(policy: Policy, profile: KidProfile, detectors: List<Detector>, random: Random) {
    suspend fun decide(snapshot: ScreenSnapshot, returnAppName: String): Decision
    fun summarize(session: SessionLog, minutes: Int): ParentSummary
}
```

Rules:
- `decide` never throws to the caller: any detector exception becomes a fail-closed `STEP_IN` with
  category `null` and reason "guardian_error" (S-05 §2).
- Allowlist check happens before detectors (`leaving_app`).
- Combination: `1 - Π(1 - w)` within a detector, and again across detectors.
- Tie-break: higher action rank, then higher score.

## Policy data (One Home)

Shipped as versioned files compiled into the brain module from `brain-lab/data/` by `scripts/gen_policy`.

| File | Schema (summary) |
| --- | --- |
| `taxonomy.yaml` | `age_bands{id: {ages,label}}`, `actions{id: text}`, `categories{id: {covers, action{band}, threshold{band}}}` |
| `lexicons/rules.yaml` | `{category: {patterns{regex: weight}, domains[]}}` |
| `orbo_lines.yaml` | `step_in{category|default: [line]}`, `nudge{…}`, `sensitive_question[]` |
| `policy.version` | Semver; bumped on any change; logged in the parent summary footer |

Regex dialect: RE2-compatible subset (works in Kotlin, Swift, Python). The generator rejects anything else.

## Model detector contract

Prompt and JSON reply defined in `brain-lab/orbo_brain/model.py`: one line of JSON mapping every category id
to 0..1. Parser is lenient (first `{…}`, unknown keys dropped, values clamped); unparseable → empty scores,
which counts as a detector error (fail closed) when the rule layer was unsure.
