package com.ayproject.xiaorobotphone.agent

import com.ayproject.xiaorobotphone.robot.TurnDirection
import kotlin.math.abs
import kotlin.math.roundToInt

enum class FollowVoiceCommand { START, STOP, NONE }

class VisualFollowController(
    private val deadZoneX: Double = 0.28,
    private val minConsecutiveFrames: Int = 2,
    private val cooldownMs: Long = 1400L,
    private val gainDeg: Double = 32.0,
    private val minTurnDeg: Int = 12,
    private val maxTurnDeg: Int = 30,
    private val maxConsecutiveFailures: Int = 2
) {
    private var consecutiveOffCenter = 0
    private var lastDirection: TurnDirection? = null
    private var lastTurnAtMs = 0L
    private var consecutiveFailures = 0

    fun reset() {
        consecutiveOffCenter = 0
        lastDirection = null
        consecutiveFailures = 0
    }

    fun markTurnSent(nowMs: Long) {
        lastTurnAtMs = nowMs
        consecutiveOffCenter = 0
    }

    fun recordTurnSuccess() {
        consecutiveFailures = 0
    }

    fun recordTurnFailure(): Boolean {
        consecutiveFailures++
        consecutiveOffCenter = 0
        return consecutiveFailures >= maxConsecutiveFailures
    }

    fun evaluate(
        enabled: Boolean,
        connected: Boolean,
        busy: Boolean,
        stopping: Boolean,
        planning: Boolean,
        searching: Boolean,
        faceDetected: Boolean,
        normX: Double,
        nowMs: Long
    ): RelativeTurn? {
        if (!enabled || !connected || busy || stopping || planning || searching || !faceDetected) {
            consecutiveOffCenter = 0
            if (!faceDetected) lastDirection = null
            return null
        }
        if (nowMs - lastTurnAtMs < cooldownMs) return null
        val absX = abs(normX)
        if (absX < deadZoneX) {
            consecutiveOffCenter = 0
            lastDirection = null
            return null
        }
        val dir = if (normX > 0) TurnDirection.LEFT else TurnDirection.RIGHT
        if (lastDirection == dir) consecutiveOffCenter++
        else {
            lastDirection = dir
            consecutiveOffCenter = 1
        }
        if (consecutiveOffCenter < minConsecutiveFrames) return null
        val deg = (absX * gainDeg).roundToInt().coerceIn(minTurnDeg, maxTurnDeg)
        return RelativeTurn(dir, deg)
    }
}

fun detectFollowCommand(input: String): FollowVoiceCommand {
    val clean = input.trim().lowercase().replace(Regex("[，,。！!？?~、\\s]"), "")
    if (clean.isEmpty() || clean.length > 26) return FollowVoiceCommand.NONE
    if (listOf("别追了", "别追", "不要追", "停止追人", "关闭追人", "取消追人", "别跟着", "不要跟着", "取消跟随", "关闭跟随", "停止跟随", "不跟了", "stopfollowing", "dontfollow")
            .any { clean.contains(it) }
    ) return FollowVoiceCommand.STOP
    if (listOf("跟着我", "追着我", "追我", "看着我转", "跟我转", "开启追人", "打开追人", "开启跟随", "打开跟随", "跟随模式", "追人模式", "眼睛追我", "followme", "startfollowing", "trackme")
            .any { clean.contains(it) }
    ) return FollowVoiceCommand.START
    return FollowVoiceCommand.NONE
}
