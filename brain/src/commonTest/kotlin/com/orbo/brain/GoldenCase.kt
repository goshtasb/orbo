package com.orbo.brain

/** One expected result from the Python reference engine (scripts/fixtures.py). */
internal data class GoldenCase(
    val id: String,
    val kind: String, // "decide" | "route" | "answer" | "app_line"
    val app: String = "",
    val text: String = "",
    val url: String? = null,
    val band: String = "little",
    val allowlist: Set<String> = emptySet(),
    val siteMode: String = "filtered",
    val allowedSites: Set<String> = emptySet(),
    val cloudHelp: Boolean = false,
    val hasLocal: Boolean = false,
    val eventIndex: Int = 0,
    val action: String,
    val category: String? = null,
    val score: Int = 0,
    val line: String? = null,
    val reason: String? = null,
    val rules: List<String> = emptyList(),
    val scores: List<Pair<String, Int>> = emptyList(),
    val tokens: List<String>? = null,
)
