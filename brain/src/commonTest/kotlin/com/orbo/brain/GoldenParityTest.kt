package com.orbo.brain

import com.orbo.brain.generated.GOLDEN_CASES
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The Kotlin brain must reproduce every decision of the Python reference exactly (ADR-005 §9). */
class GoldenParityTest {
    private val brain = Brain()
    private val gate = AskGate(brain)

    @Test
    fun everyGoldenCaseMatchesTheReference() {
        assertTrue(GOLDEN_CASES.size > 100, "golden fixtures missing")
        val failures = GOLDEN_CASES.mapNotNull { c -> runCatching { check(c) }.exceptionOrNull()?.let { "${c.id}: ${it.message}" } }
        assertTrue(failures.isEmpty(), "${failures.size} parity failures:\n" + failures.take(20).joinToString("\n"))
    }

    private fun check(c: GoldenCase) {
        when (c.kind) {
            "decide" -> {
                val d = brain.decide(Screen(c.app, c.text, c.url), Profile(c.band, c.allowlist, c.siteMode, c.allowedSites), c.eventIndex, "Paint")
                assertEquals(c.action, d.action, "action")
                assertEquals(c.category, d.category, "category")
                assertEquals(c.score, d.score, "score")
                assertEquals(c.line, d.line, "line")
                assertEquals(c.reason, d.reason, "reason")
                assertEquals(c.rules, d.rules, "rules")
                assertEquals(c.scores, d.scores, "scores")
                c.tokens?.let { assertEquals(it, tokenize(normalize(c.text, brain.policy.src.confusables)), "tokens") }
            }
            "route" -> {
                val r = gate.route(c.text, Profile(c.band, cloudHelp = c.cloudHelp), c.hasLocal, c.eventIndex)
                assertEquals(c.action, r.kind, "route")
                assertEquals(c.line, r.line, "line")
                assertEquals(c.reason, r.flag, "flag")
                assertEquals(c.rules, listOfNotNull(r.rule), "rule")
            }
            "answer" -> {
                val a = gate.checkAnswer(c.text, Profile(c.band), c.eventIndex)
                assertEquals(c.action, if (a.allowed) "allow" else "blocked", "answer")
                assertEquals(c.category, a.category, "category")
                assertEquals(c.line, a.text, "text")
                assertEquals(c.reason, a.flag, "flag")
            }
            "app_line" -> assertEquals(c.line, brain.policy.appLines.getValue(c.text).first(), "app line ${c.text}")
            else -> error("unknown kind ${c.kind}")
        }
    }
}
