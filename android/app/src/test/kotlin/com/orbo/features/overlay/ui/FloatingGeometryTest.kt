package com.orbo.features.overlay.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FloatingGeometryTest {
    private val frame = FloatingBounds(width = 360f, height = 780f)

    @Test
    fun startsBottomRightLikeTheMock() {
        assertEquals(284f to 640f, frame.start())
    }

    @Test
    fun snapsToTheNearestEdgeWithInset() {
        assertEquals(12f, frame.snapX(100f))
        assertEquals(284f, frame.snapX(200f))
    }

    @Test
    fun yNeverCoversTheAppBarOrTheGestureArea() {
        assertEquals(76f, frame.clampY(0f))
        assertEquals(688f, frame.clampY(900f)) // top edge ≤ 688: stays above the gesture area
        assertEquals(300f, frame.clampY(300f))
    }

    @Test
    fun dragNeedsEightDp() {
        assertFalse(isDrag(5f, 5f))
        assertTrue(isDrag(8f, 0f))
    }

    @Test
    fun holdRingFillsLinearlyOverTwoSeconds() {
        assertEquals(0f, holdProgress(0))
        assertEquals(0.5f, holdProgress(1000))
        assertEquals(1f, holdProgress(2500))
    }

    @Test
    fun bubbleSideFollowsTheScreenCenter() {
        assertTrue(frame.isOnLeft(12f))
        assertFalse(frame.isOnLeft(284f))
    }
}
