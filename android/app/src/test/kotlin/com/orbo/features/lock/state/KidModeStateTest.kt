package com.orbo.features.lock.state

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class KidModeStateTest {
    @Test
    fun homePressesRouteToTheActiveSessionOnlyWhileItRuns() {
        val state = KidModeState()
        assertNull(state.active)
        state.start("sam", "s1", "Sam")
        assertEquals(KidModeState.Active("sam", "s1", "Sam"), state.active)
        state.end()
        assertNull(state.active)
    }
}
