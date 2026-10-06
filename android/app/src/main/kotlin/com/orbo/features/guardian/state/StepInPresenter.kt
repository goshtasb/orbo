package com.orbo.features.guardian.state

import com.orbo.brain.Decision
import com.orbo.features.overlay.OrboPrompt
import com.orbo.features.summary.SummaryApi
import com.orbo.shared.profile.AgeBand

/** Spoken duration estimate until SP1 picks the voice (Ashkan, 2026-10-06): 75 ms per character + the design's extra second. */
fun autoReturnMs(line: String, extraMs: Long = 1000L): Long = line.length * MS_PER_CHAR + extraMs

const val MS_PER_CHAR = 75L

/**
 * Turns a brain [Decision] into what the kid sees (K4) and what the parent will read (P9). The brain decided;
 * this only renders and records. Captions for 8–12 (U3); 4–7 hear the line. Records action, category and app id
 * only (Invariant 3). Returns null for `allow`.
 */
class StepInPresenter(private val summaries: SummaryApi) {
    fun promptFor(decision: Decision, band: AgeBand): OrboPrompt? {
        val line = decision.line ?: return null
        val caption = band == AgeBand.big
        return when (decision.action) {
            "nudge" -> OrboPrompt.Nudge(line, caption)
            "step_in", "step_in_flag" -> OrboPrompt.StepIn(line, caption, autoReturnMs(line))
            else -> null
        }
    }

    suspend fun record(sessionId: String, decision: Decision, appId: String) {
        if (decision.action == "allow") return
        summaries.recordStepIn(sessionId, decision.action, decision.category, appId)
    }
}
