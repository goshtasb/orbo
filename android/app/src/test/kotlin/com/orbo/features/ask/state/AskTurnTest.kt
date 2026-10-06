package com.orbo.features.ask.state

import com.orbo.brain.AskGate
import com.orbo.brain.Brain
import com.orbo.brain.Profile
import com.orbo.features.ask.AskPhase
import com.orbo.shared.speech.Speaker
import com.orbo.testing.FakeSummaries
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private class FakeSpeaker(private val onSpeak: (String) -> Unit = {}) : Speaker {
    val spoken = ArrayList<String>()
    override suspend fun speak(text: String) { spoken += text; onSpeak(text) }
    override fun stop() = Unit
}

/** The gate decides every line; the turn never invents text (Invariant 1) and flags sensitive questions (S-05 §6). */
class AskTurnTest {
    private val gate = AskGate(Brain())
    private val big = Profile("big")

    private fun turn(transcript: String?, speaker: FakeSpeaker, summaries: FakeSummaries) =
        AskTurn(gate, speaker, { transcript }, summaries)

    @Test
    fun sensitiveQuestionGetsTheScriptedLineAndAParentFlag() = runTest {
        val speaker = FakeSpeaker(); val summaries = FakeSummaries()
        val expected = gate.route("why do people die?", big, hasLocalModel = false)
        assertEquals("scripted", expected.kind)
        turn("why do people die?", speaker, summaries).run(big, "s1", showCaption = true)
        assertEquals(listOf(expected.line), speaker.spoken)
        assertEquals(listOf("s1"), summaries.flags)
    }

    @Test
    fun ordinaryQuestionWithoutAnEngineGetsTheFallbackLineAndNoFlag() = runTest {
        val speaker = FakeSpeaker(); val summaries = FakeSummaries()
        val expected = gate.route("tell me a dog fact", big, hasLocalModel = false)
        turn("tell me a dog fact", speaker, summaries).run(big, "s1", showCaption = false)
        assertEquals(listOf(expected.line), speaker.spoken)
        assertTrue(summaries.flags.isEmpty())
    }

    @Test
    fun nothingHeardStillEndsInAScriptedLineAndIdle() = runTest {
        var phaseWhileSpeaking: AskPhase? = null
        lateinit var t: AskTurn
        val speaker = FakeSpeaker { phaseWhileSpeaking = t.phase.value }
        t = turn(null, speaker, FakeSummaries())
        t.run(big, "s1", showCaption = true)
        assertEquals(1, speaker.spoken.size)
        assertEquals(AskPhase.Speaking(speaker.spoken[0]), phaseWhileSpeaking) // caption shown for 8–12 while Orbo talks
        assertEquals(AskPhase.Idle, t.phase.value)
    }
}
