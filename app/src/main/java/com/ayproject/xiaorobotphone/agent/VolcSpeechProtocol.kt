package com.ayproject.xiaorobotphone.agent

import org.json.JSONObject

/**
 * Volcengine Coding Plan Speech Endpoints & Binary Protocol Helpers.
 * Strictly locked to /api/v3/plan/... per Coding Plan billing rules.
 */
object VolcSpeechProtocol {
    const val TTS_HTTP_URL = "https://openspeech.bytedance.com/api/v3/plan/tts/unidirectional"
    const val TTS_RESOURCE_ID = "seed-tts-2.0"
    const val TTS_DEFAULT_SPEAKER = "zh_male_ruyayichen_uranus_bigtts"
    const val TTS_SAMPLE_RATE = 24000

    const val ASR_WS_URL = "wss://openspeech.bytedance.com/api/v3/plan/sauc/bigmodel_async"
    const val ASR_RESOURCE_ID = "volc.seedasr.sauc.duration"
    const val ASR_SAMPLE_RATE = 16000

    private const val PROTO_VERSION = 0x01
    private const val HEADER_WORDS = 0x01
    private const val MSG_FULL_CLIENT_REQ = 0x01
    private const val MSG_AUDIO_ONLY_REQ = 0x02
    private const val MSG_FULL_SERVER_RESP = 0x09
    private const val MSG_SERVER_ERROR = 0x0f

    private const val FLAG_NONE = 0x00
    private const val FLAG_POS_SEQ = 0x01
    private const val FLAG_LAST_AUDIO = 0x02

    private const val SER_NONE = 0x00
    private const val SER_JSON = 0x01
    private const val COMP_NONE = 0x00
    private const val COMP_GZIP = 0x01

    fun buildAsrStartPayload(uid: String = "xiao-robot-android"): String = JSONObject().apply {
        put("user", JSONObject().put("uid", uid))
        put("audio", JSONObject().apply {
            put("format", "pcm")
            put("codec", "raw")
            put("rate", ASR_SAMPLE_RATE)
            put("bits", 16)
            put("channel", 1)
        })
        put("request", JSONObject().apply {
            put("model_name", "bigmodel")
            put("enable_itn", true)
            put("enable_punc", true)
            put("enable_ddc", true)
            put("show_utterances", true)
            put("result_type", "full")
            // Give natural breathing pauses room (1.1s instead of aggressive 480ms cut-off)
            put("end_window_size", 1100)
        })
    }.toString()

    fun buildTtsRequestBody(text: String, speaker: String): String = JSONObject().apply {
        put("user", JSONObject().put("uid", "xiao-robot-android"))
        put("req_params", JSONObject().apply {
            put("text", text)
            put("speaker", speaker.trim().ifEmpty { TTS_DEFAULT_SPEAKER })
            put("audio_params", JSONObject().apply {
                put("format", "pcm")
                put("sample_rate", TTS_SAMPLE_RATE)
            })
        })
    }.toString()

    private fun writeU32BE(target: ByteArray, offset: Int, value: Int) {
        target[offset] = ((value ushr 24) and 0xff).toByte()
        target[offset + 1] = ((value ushr 16) and 0xff).toByte()
        target[offset + 2] = ((value ushr 8) and 0xff).toByte()
        target[offset + 3] = (value and 0xff).toByte()
    }

    private fun readU32BE(src: ByteArray, offset: Int): Long =
        ((src[offset].toLong() and 0xff) shl 24) or
            ((src[offset + 1].toLong() and 0xff) shl 16) or
            ((src[offset + 2].toLong() and 0xff) shl 8) or
            (src[offset + 3].toLong() and 0xff)

    fun encodeFrame(msgType: Int, flags: Int, ser: Int, comp: Int, payload: ByteArray): ByteArray {
        val frame = ByteArray(8 + payload.size)
        frame[0] = (((PROTO_VERSION and 0x0f) shl 4) or (HEADER_WORDS and 0x0f)).toByte()
        frame[1] = (((msgType and 0x0f) shl 4) or (flags and 0x0f)).toByte()
        frame[2] = (((ser and 0x0f) shl 4) or (comp and 0x0f)).toByte()
        frame[3] = 0
        writeU32BE(frame, 4, payload.size)
        System.arraycopy(payload, 0, frame, 8, payload.size)
        return frame
    }

    fun encodeAsrStartFrame(jsonBytes: ByteArray): ByteArray =
        encodeFrame(MSG_FULL_CLIENT_REQ, FLAG_NONE, SER_JSON, COMP_NONE, jsonBytes)

    fun encodeAsrAudioFrame(pcmBytes: ByteArray, isLast: Boolean = false): ByteArray =
        encodeFrame(MSG_AUDIO_ONLY_REQ, if (isLast) FLAG_LAST_AUDIO else FLAG_NONE, SER_NONE, COMP_NONE, pcmBytes)

    sealed class AsrFrame {
        data class Result(val compressed: Boolean, val rawBytes: ByteArray) : AsrFrame()
        data class Error(val errorCode: Long) : AsrFrame()
        data object Unknown : AsrFrame()
    }

    fun parseAsrFrame(frame: ByteArray): AsrFrame {
        if (frame.size < 8) return AsrFrame.Unknown
        val headerSize = (frame[0].toInt() and 0x0f) * 4
        val msgType = (frame[1].toInt() ushr 4) and 0x0f
        val flags = frame[1].toInt() and 0x0f
        val comp = frame[2].toInt() and 0x0f
        var offset = headerSize

        if (msgType == MSG_SERVER_ERROR) {
            if (frame.size < offset + 8) return AsrFrame.Error(-1)
            return AsrFrame.Error(readU32BE(frame, offset))
        }
        if (msgType != MSG_FULL_SERVER_RESP) return AsrFrame.Unknown
        if ((flags and FLAG_POS_SEQ) != 0) {
            if (frame.size < offset + 4) return AsrFrame.Unknown
            offset += 4
        }
        if (frame.size < offset + 4) return AsrFrame.Unknown
        val size = readU32BE(frame, offset).toInt()
        offset += 4
        val end = (offset + size).coerceAtMost(frame.size)
        return AsrFrame.Result(comp == COMP_GZIP, frame.copyOfRange(offset, end))
    }

    data class AsrTextResult(val text: String, val hasDefinite: Boolean, val utteranceText: String)

    fun parseAsrJson(jsonText: String): AsrTextResult = try {
        val obj = JSONObject(jsonText)
        val res = obj.optJSONObject("result")
        if (res == null) {
            AsrTextResult("", false, "")
        } else {
            val full = res.optString("text", "").trim()
            var hasDef = false
            var lastDef = ""
            val utts = res.optJSONArray("utterances")
            if (utts != null) {
                for (i in 0 until utts.length()) {
                    val u = utts.optJSONObject(i) ?: continue
                    val t = u.optString("text", "").trim()
                    if (u.optBoolean("definite", false) && t.isNotEmpty()) {
                        hasDef = true
                        lastDef = t
                    }
                }
            }
            AsrTextResult(full, hasDef, lastDef.ifEmpty { full })
        }
    } catch (_: Exception) {
        AsrTextResult("", false, "")
    }

    data class TtsChunk(val code: Int, val message: String, val audioBase64: String)

    fun parseTtsLine(line: String): TtsChunk? {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return null
        return try {
            val obj = JSONObject(trimmed)
            TtsChunk(
                code = obj.optInt("code", -1),
                message = obj.optString("message", ""),
                audioBase64 = if (obj.isNull("data")) "" else obj.optString("data", "")
            )
        } catch (_: Exception) {
            null
        }
    }
}
