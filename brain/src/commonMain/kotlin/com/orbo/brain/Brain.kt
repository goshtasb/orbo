package com.orbo.brain

// Decision engine: docs/contracts/brain-algorithm.md §4–5. Integers only, no randomness, no clock (ADR-005).

internal const val BP = 10_000

public data class Screen(val app: String, val text: String = "", val url: String? = null)

public data class Profile(
    val band: String,                              // "little" | "big"
    val allowlist: Set<String> = emptySet(),       // empty = only the Orbo launcher (default deny)
    val siteMode: String = "allowlist",            // "allowlist" | "filtered"
    val allowedSites: Set<String> = emptySet(),
    val cloudHelp: Boolean = false,
)

public data class Decision(
    val action: String,
    val category: String?,
    val score: Int,
    val line: String?,
    val reason: String,
    val rules: List<String> = emptyList(),
    val scores: List<Pair<String, Int>> = emptyList(),
    val policy: String = "",
)

/** Extra evidence source. May only add (monotonic, ADR-005 §7). Not part of the v1 guarantee. */
public fun interface Detector {
    public fun scores(screen: Screen): Pair<Map<String, Int>, List<String>>
}

/** 1 - Π(1 - w) in basis points; weights sorted descending; floor at every step. */
public fun combine(weights: List<Int>): Int {
    var miss = BP.toLong()
    for (w in weights.sortedDescending()) miss = (miss * (BP - w)) / BP
    return (BP - miss).toInt()
}

public class Brain(
    public val policy: Policy = Policy.current,
    private val extraDetectors: List<Detector> = emptyList(),
) {
    private val src get() = policy.src

    public fun ruleScores(text: String, url: String? = null): Pair<Map<String, Int>, List<String>> {
        val tokens = tokenize(normalize(text, src.confusables))
        val host = hostOf(url, src.confusables)
        val perCat = LinkedHashMap<String, MutableList<Int>>()
        val fired = ArrayList<String>()
        for (r in policy.phrases) if (phraseFires(tokens, r.slots)) {
            perCat.getOrPut(r.category) { ArrayList() }.add(r.weight)
            fired.add(r.id)
        }
        for (d in policy.domains) if (hostMatches(host, d.pattern)) {
            perCat.getOrPut(d.category) { ArrayList() }.add(d.weight)
            fired.add(d.id)
        }
        return perCat.mapValues { combine(it.value) } to fired
    }

    /** Total and fail-closed: any error becomes a step-in, never an allow (S-05 §2). */
    public fun decide(screen: Screen, profile: Profile, eventIndex: Int = 0, returnApp: String = "your app"): Decision =
        try {
            decideOrThrow(screen, profile, eventIndex, returnApp)
        } catch (e: Exception) {
            Decision("step_in", null, BP, line("step_in", null, eventIndex, returnApp), "guardian_error", policy = src.version)
        }

    private fun decideOrThrow(s: Screen, p: Profile, idx: Int, app: String): Decision {
        if (s.app != src.launcher && s.app !in p.allowlist) return block("app_not_allowed", idx, app)
        if (s.app in src.browsers && p.siteMode == "allowlist") {
            val host = hostOf(s.url, src.confusables)
            if (p.allowedSites.none { hostMatches(host, it) }) return block("site_not_allowed", idx, app)
        }
        val (ruleScores, ruleIds) = ruleScores(s.text, s.url)
        val scores = ruleScores.toMutableMap()
        val fired = ruleIds.toMutableList()
        for (det in extraDetectors) {
            val (more, ids) = det.scores(s)
            for ((c, v) in more) if (c in src.threshold) scores[c] = combine(listOf(scores[c] ?: 0, v))
            fired += ids
        }
        // Highest action rank, then highest score, then earliest category (brain-algorithm.md §5.4).
        val bestCat = policy.categories.withIndex()
            .filter { (_, cat) ->
                val score = scores[cat] ?: 0
                score > 0 && score >= src.threshold.getValue(cat).getValue(p.band)
            }
            .maxWithOrNull(
                compareBy<IndexedValue<String>>(
                    { Policy.ACTIONS.indexOf(src.action.getValue(it.value).getValue(p.band)) },
                    { scores.getValue(it.value) },
                    { -it.index },
                ),
            )?.value
        val ordered = policy.categories.filter { it in scores }.map { it to scores.getValue(it) }
        val rules = fired.sorted()
        val cat = bestCat ?: return Decision("allow", null, 0, null, "no_rule", rules, ordered, src.version)
        val action = src.action.getValue(cat).getValue(p.band)
        val kind = if (action == "nudge") "nudge" else "step_in"
        return Decision(action, cat, scores.getValue(cat), line(kind, cat, idx, app), "rule", rules, ordered, src.version)
    }

    private fun block(reason: String, idx: Int, app: String) =
        Decision("step_in", "leaving_app", BP, line("step_in", "leaving_app", idx, app), reason, policy = src.version)

    internal fun line(kind: String, category: String?, idx: Int, app: String): String {
        val byKind = src.lines.getValue(kind)
        val pool = byKind[category ?: "default"]?.takeIf { it.isNotEmpty() } ?: byKind.getValue("default")
        return pool[idx.mod(pool.size)].replace("{app}", app)
    }
}
