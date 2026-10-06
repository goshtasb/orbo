package com.orbo.shared.orbo

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OrboMotionTest {
    @Test
    fun loopsStartAndEndOnTheSameFrame() {
        for (state in OrboState.entries.filter { loops(it) }) {
            assertEquals(frameAt(state, 0f), frameAt(state, 1f), "$state loop is not seamless")
        }
    }

    @Test
    fun stepInPopsFromInvisibleToRest() {
        val start = frameAt(OrboState.StepIn, 0f)
        assertEquals(0f, start.opacity)
        assertEquals(0.35f, start.scaleX)
        assertEquals(BodyFrame(), frameAt(OrboState.StepIn, 1f))
    }

    @Test
    fun idleBobPeaksAtMidpoint() {
        val mid = frameAt(OrboState.Idle, 0.5f)
        assertEquals(-0.06f, mid.translateY, 1e-4f)
        assertTrue(mid.scaleY > 1f && mid.scaleX < 1f)
    }

    @Test
    fun blinkClosesAt95PercentAndReopens() {
        assertEquals(1f, blinkAt(0.5f))
        assertEquals(0.1f, blinkAt(0.95f), 1e-4f)
        assertEquals(1f, blinkAt(1f), 1e-4f)
    }

    @Test
    fun reduceMotionPosesMatchTheSpec() {
        assertEquals(BodyFrame(scaleX = 1.1f, scaleY = 1.1f), staticFrame(OrboState.Listening))
        assertEquals(BodyFrame(rotate = -6f), staticFrame(OrboState.Thinking))
        assertEquals(BodyFrame(translateY = 0.04f, scaleX = 1.04f, scaleY = 0.94f), staticFrame(OrboState.Sleepy))
    }
}
