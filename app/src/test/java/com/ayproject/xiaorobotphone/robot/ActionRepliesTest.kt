package com.ayproject.xiaorobotphone.robot

import org.junit.Assert.*
import org.junit.Test

class ActionRepliesTest {
    private fun reply(raw: String, move: Boolean = false, turn: Boolean = false) =
        terminalOutcome(RobotProtocol.parseFrame(raw), 42, raw, move, turn)

    @Test fun acceptanceAndStaleFramesCannotFinishAnAction() {
        for (frame in listOf("K|42", "F|41|0", "E|41|2", "F|42", "I|0|4000|-1|-1|1")) {
            assertNull(frame, reply(frame))
        }
    }

    @Test fun cancellationTimeoutAndRejectionAreDistinct() {
        assertEquals(ActionState.CANCELLED, reply("F|42|1")?.state)
        assertEquals(ActionState.TIMED_OUT, reply("F|42|2")?.state)
        assertEquals(ActionState.FAILED, reply("F|42|3")?.state)
        assertEquals(ActionState.REJECTED, reply("E|42|4")?.state)
        assertEquals(ActionState.REJECTED, reply("E|42|0")?.state)
        assertEquals(ActionState.COMPLETED, reply("F|42|0")?.state)
    }

    @Test fun measuredResultsUseTheRequestedUnit() {
        val forward = reply("F|42|0|298", move = true)!!
        val left = reply("F|42|0|89.5", turn = true)!!
        assertEquals(298.0, forward.measuredMm!!, 0.001)
        assertNull(forward.measuredDeg)
        assertEquals(89.5, left.measuredDeg!!, 0.001)
        assertNull(left.measuredMm)
    }

    @Test fun lateTimerCannotCancelStopOrAnotherSession() {
        val timer = ReplyDeadline(session = 3, sequence = 42)
        assertTrue(timer.isCurrent(3, 42, busy = true))
        assertFalse(timer.isCurrent(3, 42, busy = false))
        assertFalse(timer.isCurrent(3, 43, busy = true))
        assertFalse(timer.isCurrent(4, 42, busy = true))
    }
}
