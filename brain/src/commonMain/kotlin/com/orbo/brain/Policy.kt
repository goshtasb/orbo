package com.orbo.brain

import com.orbo.brain.generated.GENERATED_POLICY

/** A rule as written in the One Home data files (phrase DSL or host suffix). */
public data class RawRule(val id: String, val category: String, val weight: Int, val pattern: String)

/** Policy exactly as generated from brain-lab/data by scripts/gen_brain.py. */
public class PolicySource(
    public val version: String,
    public val digest: String,
    public val categories: List<String>,
    public val action: Map<String, Map<String, String>>,
    public val threshold: Map<String, Map<String, Int>>,
    public val phrases: List<RawRule>,
    public val domains: List<RawRule>,
    public val lines: Map<String, Map<String, List<String>>>,
    public val sensitiveLines: List<String>,
    public val fallbackLines: List<String>,
    public val appLines: Map<String, List<String>>, // time_warning | time_up | fail_closed (R13)
    public val sensitive: List<RawRule>,
    public val hard: List<RawRule>,
    public val hardTokenCount: Int,
    public val confusables: Map<Char, String>,
    public val launcher: String,
    public val browsers: Set<String>,
    public val lockedByDefault: Set<String>, // P4 locked list (A5)
    public val systemWindows: Set<String>, // window packages the guardian never scores
)

internal class CompiledRule(val id: String, val category: String, val weight: Int, val slots: List<Slot>)

/** Compiled, validated policy. Construction fails loudly on any invalid data (never at decision time). */
public class Policy internal constructor(internal val src: PolicySource) {
    internal val categories = src.categories
    internal val phrases = src.phrases.map { compile(it) }
    internal val domains = src.domains
    internal val sensitive = src.sensitive.map { compile(it) }
    internal val hard = src.hard.map { compile(it) }

    init {
        for (c in categories) for (band in BANDS) {
            require(src.action.getValue(c).getValue(band) in ACTIONS) { "$c: unknown action" }
            require(src.threshold.getValue(c).getValue(band) in 1..BP) { "$c: threshold out of range" }
        }
        for ((key, lines) in src.appLines) require(lines.isNotEmpty() && lines.all { it.isNotBlank() }) { "app.$key: empty line" }
        require(src.lockedByDefault.none { it in src.browsers || it == src.launcher }) { "locked_by_default: browser or launcher" }
        require(src.systemWindows.none { it in src.browsers || it in src.lockedByDefault || it == src.launcher }) { "system_windows overlap" }
        val ids = (src.phrases + src.domains).map { it.id }
        require(ids.size == ids.toSet().size) { "duplicate rule id" }
        for (r in src.phrases + src.domains) {
            require(r.category in categories) { "${r.id}: unknown category" }
            require(r.weight in 1..BP) { "${r.id}: weight out of range" }
        }
    }

    public val version: String get() = src.version
    public val digest: String get() = src.digest

    /** System dialogs and shades (pinning prompt, permission dialogs): not apps, never scored by the guardian. */
    public val systemWindows: Set<String> get() = src.systemWindows

    /** Apps setup never pre-approves and P4 shows locked (general AI chat apps, A5). */
    public val lockedByDefault: Set<String> get() = src.lockedByDefault

    /** Kid-facing app lines for K5 / F1, by key; the shell speaks `appLines.getValue(key).first()`. */
    public val appLines: Map<String, List<String>> get() = src.appLines

    private fun compile(r: RawRule) = CompiledRule(r.id, r.category, r.weight, compilePhrase(r.pattern, src.confusables))

    public companion object {
        /** The policy compiled into this build. */
        public val current: Policy by lazy { Policy(GENERATED_POLICY) }
        internal val BANDS = listOf("little", "big")
        internal val ACTIONS = listOf("allow", "nudge", "step_in", "step_in_flag")
    }
}
