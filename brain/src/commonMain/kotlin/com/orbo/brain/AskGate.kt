package com.orbo.brain

// Ask gate: docs/contracts/brain-algorithm.md §6. Deterministic routing and answer checking.
// Producing an answer (on-device model, Claude via the relay) is the shell's job; every answer passes
// checkAnswer() before Orbo speaks it.

public data class Route(val kind: String, val line: String?, val flag: String?, val rule: String?)

public data class AnswerCheck(val allowed: Boolean, val text: String, val flag: String?, val category: String?)

public class AskGate(private val brain: Brain = Brain()) {
    private val policy get() = brain.policy
    private val src get() = policy.src

    public fun route(question: String, profile: Profile, hasLocalModel: Boolean, eventIndex: Int = 0): Route {
        val tokens = tokenize(normalize(question, src.confusables))
        policy.sensitive.firstOrNull { phraseFires(tokens, it.slots) }?.let {
            return Route("scripted", pick(src.sensitiveLines, eventIndex), "sensitive_question", it.id)
        }
        if (profile.cloudHelp) {
            val hard = policy.hard.firstOrNull { phraseFires(tokens, it.slots) }?.id
            if (hard != null || tokens.size > src.hardTokenCount) {
                return Route("cloud", null, null, hard ?: "ask.long_question")
            }
        }
        if (hasLocalModel) return Route("local", null, null, null)
        return Route("scripted", pick(src.fallbackLines, eventIndex), null, null)
    }

    public fun checkAnswer(answer: String, profile: Profile, eventIndex: Int = 0): AnswerCheck {
        val (scores, _) = brain.ruleScores(answer)
        for (cat in policy.categories) {
            val score = scores[cat] ?: 0
            if (score > 0 && score >= src.threshold.getValue(cat).getValue(profile.band)) {
                return AnswerCheck(false, pick(src.sensitiveLines, eventIndex), "unsafe_answer_blocked", cat)
            }
        }
        return AnswerCheck(true, answer, null, null)
    }

    private fun pick(lines: List<String>, idx: Int) = lines[idx.mod(lines.size)]
}
