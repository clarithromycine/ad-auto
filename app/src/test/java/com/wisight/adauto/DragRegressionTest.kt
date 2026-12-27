package com.wisight.adauto

import com.wisight.adauto.core.PendingScan
import com.wisight.adauto.service.BallAxis
import org.junit.Assert.*
import org.junit.Test

class DragRegressionTest {
    @Test fun landscapeLeftEdge() {
        val x = BallAxis()
        assertEquals(0, x.resize(2670 - 134, 168, -1301))
        x.begin(2536, 168, 134 - 134, 218f)
        assertEquals(240, x.move(458f))
    }

    @Test fun reversingAfterOvershootMovesImmediately() {
        val x = BallAxis()
        x.begin(1200, 168, 1020, 1100f)
        assertEquals(1032, x.move(1198f))
        assertEquals(1031, x.move(1197f))
        assertEquals(0, x.move(0f))
        assertEquals(1, x.move(1f))
    }

    @Test fun rotationPreservesRelativePosition() {
        val y = BallAxis()
        assertEquals(1251, y.resize(2670, 168, 1251))
        assertEquals(516, y.resize(1200, 168, 1251))
        assertEquals(0, y.resize(100, 168, 516))
    }

    @Test fun contentBurstKeepsWindowChangeAndQueuesOnlyOneScan() {
        val events = PendingScan()
        assertTrue(events.offer(false))
        assertFalse(events.offer(true))
        repeat(1000) { assertFalse(events.offer(false)) }
        assertTrue(events.take())
        assertTrue(events.offer(false))
        assertFalse(events.take())
    }
}
