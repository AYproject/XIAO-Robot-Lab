package com.ayproject.xiaorobotphone.robot

// A timer from an older connection must not stop a new action after sequence reuse.
internal data class ReplyDeadline(val session: Int, val sequence: Int) {
    fun isCurrent(currentSession: Int, pendingSequence: Int, busy: Boolean): Boolean =
        busy && session == currentSession && sequence == pendingSequence
}

// Only a matching F/E ends an action. K acknowledges acceptance, not completion.
internal fun terminalOutcome(
    parsed: ParsedFrame,
    seq: Int,
    raw: String,
    wasMove: Boolean,
    wasTurn: Boolean
): ActionOutcome? {
    val code = when (parsed) {
        is ParsedFrame.Finish -> if (parsed.seq == seq) parsed.code else return null
        is ParsedFrame.Error -> if (parsed.seq == seq) parsed.code else return null
        else -> return null
    }
    val state = when {
        parsed is ParsedFrame.Error -> ActionState.REJECTED
        code == 0 -> ActionState.COMPLETED
        code == 1 -> ActionState.CANCELLED
        code == 2 -> ActionState.TIMED_OUT
        else -> ActionState.FAILED
    }
    val meas = if (parsed is ParsedFrame.Finish) parsed.measurement else null
    return ActionOutcome(
        state = state,
        seq = seq,
        code = code,
        measuredMm = if (wasMove) meas else null,
        measuredDeg = if (wasTurn) meas else null,
        rawFrame = raw,
        message = RobotProtocol.describeResultCode(code)
    )
}
