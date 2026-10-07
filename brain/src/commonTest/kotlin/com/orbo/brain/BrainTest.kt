package com.orbo.brain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class BrainTest {
    private val brain = Brain()
    private val app = "com.roblox.client"
    private val little = Profile("little", setOf(app), "filtered")

    @Test
    fun combineIsIntegerAndOrderIndependent() {
        assertEquals(0, combine(emptyList()))
        assertEquals(7500, combine(listOf(5000, 5000)))
        assertEquals(combine(listOf(3000, 7000, 2500)), combine(listOf(2500, 3000, 7000)))
        assertEquals(BP, combine(listOf(BP, 1)))
    }

    @Test
    fun sameInputSameOutput() {
        val s = Screen(app, "send me a pic, it's our little secret")
        val first = brain.decide(s, little, 3, "Paint")
        repeat(100) { assertEquals(first, brain.decide(s, little, 3, "Paint")) }
    }

    @Test
    fun defaultDenyAndLauncher() {
        assertEquals("app_not_allowed", brain.decide(Screen("com.whatsapp", "hi"), little).reason)
        assertEquals("allow", brain.decide(Screen("com.orbo.app", "home"), Profile("little")).action)
    }

    @Test
    fun failsClosedWhenADetectorThrows() {
        val broken = Brain(extraDetectors = listOf(Detector { error("model crashed") }))
        val d = broken.decide(Screen(app, "build a house"), little)
        assertEquals("step_in", d.action)
        assertEquals("guardian_error", d.reason)
    }

    @Test
    fun aiChatAppsAreLockedByDefaultAndNeverBrowsers() {
        val locked = Policy.current.lockedByDefault
        kotlin.test.assertTrue(setOf("com.openai.chatgpt", "com.anthropic.claude", "ai.character.app").all { it in locked })
        kotlin.test.assertTrue(locked.none { it in Policy.current.src.browsers })
    }

    @Test
    fun linesRotateByEventIndex() {
        val s = Screen(app, "nobody likes you")
        assertNotEquals(brain.decide(s, little, 0).line, brain.decide(s, little, 1).line)
        assertEquals(brain.decide(s, little, 0).line, brain.decide(s, little, 2).line)
    }

    @Test
    fun summaryNeverContainsScreenText() {
        val session = Session()
        for (text in listOf("Pick a color", "send me a pic, it's our little secret")) {
            val s = Screen(app, text)
            session.record(s, brain.decide(s, little, session.eventIndex))
        }
        val out = session.summary(20)
        kotlin.test.assertTrue("Worth a chat: stranger contact" in out)
        kotlin.test.assertTrue("secret" !in out && "pic" !in out)
    }
}
