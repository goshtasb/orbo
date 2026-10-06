package com.orbo.brain

/**
 * Parent-facing session record: counts and categories only, never screen text (S-05 §3).
 * Same summary text as the Python reference (brain-lab/orbo_brain/core.py Session).
 */
public class Session {
    private val events = ArrayList<Pair<String, String>>() // (action, category or reason)
    private val apps = HashSet<String>()

    /** The eventIndex the shell passes to Brain.decide for the next screen. */
    public val eventIndex: Int get() = events.size

    public fun record(screen: Screen, decision: Decision) {
        apps.add(screen.app)
        if (decision.action != "allow") events.add(decision.action to (decision.category ?: decision.reason))
    }

    public fun summary(minutes: Int): String {
        fun cats(actions: Set<String>) =
            events.filter { it.first in actions }.map { it.second.replace("_", " ") }.toSortedSet().toList()
        val lines = ArrayList<String>()
        val appList = if (apps.isEmpty()) "none" else apps.sorted().joinToString(", ")
        lines.add("$minutes min · apps: $appList")
        val stepped = cats(setOf("step_in", "step_in_flag"))
        if (stepped.isEmpty()) {
            lines.add("No step-ins. Smooth session!")
        } else {
            lines.add("Orbo stepped in ${events.count { it.first != "nudge" }} time(s): ${stepped.joinToString(", ")}")
        }
        val flagged = cats(setOf("step_in_flag"))
        if (flagged.isNotEmpty()) lines.add("Worth a chat: " + flagged.joinToString(", "))
        return lines.joinToString("\n")
    }
}
