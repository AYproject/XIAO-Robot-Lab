package com.ayproject.xiaorobotphone.agent

import kotlin.math.sqrt

enum class VadEvent { NONE, SPEECH_START, SPEECH_END, BARGE_IN }

data class VadOptions(
    val minSpeechRms: Double = 800.0,
    val bargeInMultiplier: Double = 3.6,
    val noiseMultiplier: Double = 3.2,
    val speechTriggerMs: Int = 200,
    val silenceEndMs: Int = 1250
)

fun computePcm16Rms(pcmBytes: ByteArray): Double {
    val count = pcmBytes.size / 2
    if (count <= 0) return 0.0
    var sumSq = 0.0
    for (i in 0 until count) {
        val lo = pcmBytes[i * 2].toInt() and 0xff
        val hi = pcmBytes[i * 2 + 1].toInt()
        val sample = (hi shl 8) or lo
        sumSq += sample.toDouble() * sample.toDouble()
    }
    return sqrt(sumSq / count)
}

class AdaptiveVad(private val opts: VadOptions = VadOptions()) {
    private var noiseFloor = 140.0
    private var speaking = false
    private var voiceAccumMs = 0
    private var silenceAccumMs = 0

    fun reset() {
        speaking = false
        voiceAccumMs = 0
        silenceAccumMs = 0
    }

    fun processFrame(pcmBytes: ByteArray, frameMs: Int, ttsPlaying: Boolean): VadEvent {
        val rms = computePcm16Rms(pcmBytes)
        val baseThreshold = maxOf(opts.minSpeechRms, noiseFloor * opts.noiseMultiplier)
        val activeThreshold = if (ttsPlaying) baseThreshold * opts.bargeInMultiplier else baseThreshold
        val isVoice = rms >= activeThreshold

        if (!speaking) {
            if (isVoice) {
                voiceAccumMs += frameMs
                val needed = if (ttsPlaying) opts.speechTriggerMs + 80 else opts.speechTriggerMs
                if (voiceAccumMs >= needed) {
                    speaking = true
                    voiceAccumMs = 0
                    silenceAccumMs = 0
                    return if (ttsPlaying) VadEvent.BARGE_IN else VadEvent.SPEECH_START
                }
            } else {
                voiceAccumMs = 0
                if (!ttsPlaying && rms < baseThreshold) {
                    noiseFloor = (noiseFloor * 0.94 + rms * 0.06).coerceAtLeast(60.0)
                }
            }
            return VadEvent.NONE
        }

        if (isVoice || rms >= baseThreshold * 0.72) {
            silenceAccumMs = 0
        } else {
            silenceAccumMs += frameMs
            if (silenceAccumMs >= opts.silenceEndMs) {
                speaking = false
                silenceAccumMs = 0
                return VadEvent.SPEECH_END
            }
        }
        return VadEvent.NONE
    }
}
