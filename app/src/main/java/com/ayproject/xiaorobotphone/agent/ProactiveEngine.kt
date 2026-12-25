package com.ayproject.xiaorobotphone.agent

import kotlin.math.abs

enum class ProactiveEventKind {
    NONE,
    USER_RETURNED,
    USER_APPROACHED,
    SCENE_CHANGED,
    IDLE_CURIOUS,
    LOW_BATTERY
}

data class ProactiveInput(
    val enabled: Boolean,
    val connected: Boolean,
    val busy: Boolean,
    val stopping: Boolean,
    val planning: Boolean,
    val searching: Boolean,
    val speaking: Boolean,
    val faceTrackingOn: Boolean,
    val faceDetected: Boolean,
    val faceDistanceCm: Int?,
    val sceneDiffScore: Double,
    val batteryMv: Int,
    val lastUserInteractionAtMs: Long,
    val nowMs: Long
)

data class ProactiveDecision(val kind: ProactiveEventKind, val reason: String = "")

fun compareLumaGrids(prev: IntArray, next: IntArray): Double {
    val n = minOf(prev.size, next.size)
    if (n == 0) return 0.0
    var totalDiff = 0.0
    var strong = 0
    for (i in 0 until n) {
        val d = abs(prev[i] - next[i])
        totalDiff += d
        if (d >= 26) strong++
    }
    val meanNorm = totalDiff / (n * 255.0)
    val ratioChanged = strong.toDouble() / n
    return maxOf(meanNorm, ratioChanged * 0.6)
}

class ProactiveEngine {
    private val userAbsentMs = 20_000L
    private val minSpokenGapMs = 32_000L
    private val idleMicroGapMs = 38_000L
    private val sceneDiffThreshold = 0.16
    private val sceneCooldownMs = 48_000L
    private val lowBatteryMv = 6800
    private val lowBatteryCooldownMs = 300_000L

    private var lastFaceSeenAtMs = 0L
    private var wasFacePresent = false
    private var lastFaceDistCm: Int? = null
    private var lastSpokenAtMs = 0L
    private var lastMicroAtMs = 0L
    private var lastSceneAtMs = 0L
    private var lastLowBatAtMs = 0L

    fun reset(nowMs: Long = System.currentTimeMillis()) {
        lastFaceSeenAtMs = nowMs
        wasFacePresent = false
        lastFaceDistCm = null
        lastSpokenAtMs = nowMs
        lastMicroAtMs = nowMs
        lastSceneAtMs = nowMs
        lastLowBatAtMs = 0L
    }

    fun evaluate(input: ProactiveInput): ProactiveDecision {
        val canSpeak = input.nowMs - lastSpokenAtMs >= minSpokenGapMs &&
            input.nowMs - input.lastUserInteractionAtMs >= 10_000L

        val prevPresent = wasFacePresent
        val prevSeenMs = lastFaceSeenAtMs
        val prevDist = lastFaceDistCm

        if (input.faceTrackingOn) {
            if (input.faceDetected) {
                wasFacePresent = true
                lastFaceSeenAtMs = input.nowMs
                if (input.faceDistanceCm != null) lastFaceDistCm = input.faceDistanceCm
            } else {
                wasFacePresent = false
                lastFaceDistCm = null
            }
        }

        if (!input.enabled || input.busy || input.stopping || input.planning || input.searching || input.speaking) {
            return ProactiveDecision(ProactiveEventKind.NONE)
        }

        if (input.connected && input.batteryMv in 1 until lowBatteryMv &&
            (lastLowBatAtMs == 0L || input.nowMs - lastLowBatAtMs >= lowBatteryCooldownMs)
        ) {
            lastLowBatAtMs = input.nowMs
            lastSpokenAtMs = input.nowMs
            lastMicroAtMs = input.nowMs
            return ProactiveDecision(ProactiveEventKind.LOW_BATTERY, "电池电压偏低")
        }

        if (input.faceTrackingOn && input.faceDetected && !prevPresent && prevSeenMs > 0L &&
            input.nowMs - prevSeenMs >= userAbsentMs && canSpeak
        ) {
            lastSpokenAtMs = input.nowMs
            lastMicroAtMs = input.nowMs
            return ProactiveDecision(ProactiveEventKind.USER_RETURNED, "用户重新出现")
        }

        if (input.faceTrackingOn && input.faceDetected && prevDist != null && input.faceDistanceCm != null &&
            input.faceDistanceCm <= 45 && prevDist - input.faceDistanceCm >= 20 && canSpeak
        ) {
            lastSpokenAtMs = input.nowMs
            lastMicroAtMs = input.nowMs
            return ProactiveDecision(ProactiveEventKind.USER_APPROACHED, "用户凑近")
        }

        if (input.sceneDiffScore >= sceneDiffThreshold &&
            input.nowMs - lastSceneAtMs >= sceneCooldownMs && canSpeak
        ) {
            lastSceneAtMs = input.nowMs
            lastSpokenAtMs = input.nowMs
            lastMicroAtMs = input.nowMs
            return ProactiveDecision(ProactiveEventKind.SCENE_CHANGED, "画面显著变化")
        }

        if (input.connected &&
            input.nowMs - input.lastUserInteractionAtMs >= idleMicroGapMs &&
            input.nowMs - lastMicroAtMs >= idleMicroGapMs
        ) {
            lastMicroAtMs = input.nowMs
            return ProactiveDecision(ProactiveEventKind.IDLE_CURIOUS, "闲置微动作")
        }

        return ProactiveDecision(ProactiveEventKind.NONE)
    }
}
