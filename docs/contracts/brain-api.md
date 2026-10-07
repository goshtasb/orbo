# Contract — Brain API (KMP) and Policy Data

The one interface platforms use. Mirrors the Python reference (`brain-lab/orbo_brain/core.py`); parity tests
hold both to identical outputs on the eval set.

## Kotlin API (commonMain, `com.orbo.brain`)

The real signatures live in `brain/src/commonMain`; this is a summary (code beats docs).

```kotlin
data class Screen(val app: String, val text: String = "", val url: String? = null)
data class Profile(val band: String, val allowlist: Set<String> = emptySet(),
                   val siteMode: String = "allowlist", val allowedSites: Set<String> = emptySet(),
                   val cloudHelp: Boolean = false)
data class Decision(val action: String,            // allow | nudge | step_in | step_in_flag
                    val category: String?, val score: Int /* basis points */, val line: String?,
                    val reason: String,            // rule | no_rule | app_not_allowed | site_not_allowed | guardian_error
                    val rules: List<String>, val scores: List<Pair<String, Int>>, val policy: String)
fun interface Detector { fun scores(screen: Screen): Pair<Map<String, Int>, List<String>> }  // optional, add-only

class Brain(policy: Policy = Policy.current, extraDetectors: List<Detector> = emptyList()) {
    fun decide(screen: Screen, profile: Profile, eventIndex: Int = 0, returnApp: String = "your app"): Decision
    fun ruleScores(text: String, url: String? = null): Pair<Map<String, Int>, List<String>>
}
class AskGate(brain: Brain) {
    fun route(question: String, profile: Profile, hasLocalModel: Boolean, eventIndex: Int = 0): Route
    fun checkAnswer(answer: String, profile: Profile, eventIndex: Int = 0): AnswerCheck
}
class Session { val eventIndex: Int; fun record(screen: Screen, decision: Decision); fun summary(minutes: Int): String }
```

Rules (normative detail in [brain-algorithm.md](./brain-algorithm.md)):
- `decide` never throws: any error becomes `step_in` with reason `guardian_error` (fail closed).
- Default deny: only the Orbo launcher and allowlisted apps; browsers obey `siteMode`.
- Integer basis-point scores; deterministic tie-break; lines chosen by `eventIndex`, never at random.

## Policy data (One Home)

Compiled into `brain/src/commonMain/.../generated/GeneratedPolicy.kt` from `brain-lab/data/` by `scripts/gen_brain.py`.

| File | Schema (summary) |
| --- | --- |
| `taxonomy.yaml` | `age_bands{id: {ages,label}}`, `actions{id: text}`, `categories{id: {covers, action{band}, threshold{band}}}` |
| `lexicons/rules.yaml` | `{category: {phrases: [[id, weight_bp, phrase]], domains: [[id, weight_bp, suffix]]}}` |
| `orbo_lines.yaml` | `step_in{category|default: [line]}`, `nudge{…}`, `sensitive_question[]`, `fallback[]`, `app{time_warning|time_up|fail_closed: [line]}` (R13: K5/F1 lines) |
| `ask.yaml`, `normalize.yaml`, `apps.yaml` | Ask gate phrases, confusables table, launcher and browser ids, `locked_by_default` app ids (A5) |
| `policy.version` | Semver; bumped on ANY change to the data files, comment-only included (any digest change = bump; Ashkan, 2026-10-06); carried on every decision |

No regular expressions: rules use the phrase DSL (brain-algorithm.md §3), identical on every platform.

## Optional model detector (not in v1)

A statistical model is outside the guarantee (ADR-005 §8). If ever enabled it is a `Detector` passed to
`Brain(extraDetectors = …)`: it can only add evidence, its scores are converted to basis points at the
boundary, and any error from it makes the decision fail closed. Experiment code: `brain-lab/orbo_brain/model.py`.
