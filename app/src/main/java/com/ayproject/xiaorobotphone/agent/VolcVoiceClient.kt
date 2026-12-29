package com.ayproject.xiaorobotphone.agent

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import okio.ByteString.Companion.toByteString
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

enum class TtsResult { OK, CANCELLED, ERROR }

interface LiveVoiceCallbacks {
    fun onPartialText(text: String)
    fun onUtteranceReady(text: String)
    fun onBargeIn()
    fun onSpeakingChange(speaking: Boolean)
    fun onStatus(text: String)
    fun onError(message: String)
}

/**
 * Scheme A Live Duplex Voice Engine on Android:
 * - Loudspeaker communication route + hardware AEC/NS
 * - Volcengine Coding Plan Seed ASR 2.0 (WSS /api/v3/plan/sauc/bigmodel_async)
 * - Volcengine Coding Plan Seed TTS 2.0 (HTTPS NDJSON /api/v3/plan/tts/unidirectional)
 * - AdaptiveVad strictly for fast TTS barge-in (650 ms grace after TTS starts)
 */
class VolcVoiceClient(private val context: Context) {
    private val tag = "XiaoVolcVoice"
    private val captureChunkBytes = 1280 // 40 ms at 16 kHz, 16-bit mono
    private val captureChunkMs = 40
    private val mainHandler = Handler(Looper.getMainLooper())
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .pingInterval(15, TimeUnit.SECONDS)
        .build()

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val vad = AdaptiveVad()
    private val ttsEpoch = AtomicInteger(0)
    private val asrEpoch = AtomicInteger(0)
    private val activeTtsCall = AtomicReference<Call?>(null)

    @Volatile private var active = false
    @Volatile private var asrReady = false
    @Volatile private var asrConnected = false
    @Volatile private var speaking = false
    @Volatile private var apiKey = ""
    @Volatile private var speaker = VolcSpeechProtocol.TTS_DEFAULT_SPEAKER
    @Volatile private var callbacks: LiveVoiceCallbacks? = null

    @Volatile private var latestTranscript = ""
    @Volatile private var lastEmittedTranscript = ""
    @Volatile private var ttsStartedAt = 0L
    @Volatile private var echoMuteUntilMs = 0L

    private var asrSocket: WebSocket? = null
    private var audioRecord: AudioRecord? = null
    private var aec: AcousticEchoCanceler? = null
    private var ns: NoiseSuppressor? = null
    private var recordThread: Thread? = null
    private var audioTrack: AudioTrack? = null
    private val trackLock = Any()
    private val pendingLock = Any()
    private val pendingChunks = ArrayDeque<ByteArray>()
    private val bargeLock = Any()
    private val bargePreRoll = ArrayDeque<ByteArray>()

    private var endGraceRunnable: Runnable? = null
    private var reconnectRunnable: Runnable? = null

    fun isActive(): Boolean = active
    fun isSpeaking(): Boolean = speaking

    private fun postMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block()
        else mainHandler.post(block)
    }

    /**
     * Force standard MEDIA loudspeaker routing (MODE_NORMAL + USAGE_MEDIA) so HarmonyOS 4.2 /
     * Android 12 NEVER flips into earpiece call mode (STREAM_VOICE_CALL) or displays tiny volume.
     */
    @Suppress("DEPRECATION")
    private fun ensureMediaLoudspeakerRoute() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                audioManager.clearCommunicationDevice()
            } else {
                audioManager.isSpeakerphoneOn = false
            }
            if (audioManager.mode != AudioManager.MODE_NORMAL) {
                audioManager.mode = AudioManager.MODE_NORMAL
                Log.i(tag, "forced AudioManager.MODE_NORMAL (media loudspeaker)")
            }
        } catch (e: Exception) {
            Log.w(tag, "ensureMediaLoudspeakerRoute err: ${e.javaClass.simpleName}")
        }
    }

    private fun ensureAudioTrack(): AudioTrack {
        synchronized(trackLock) {
            audioTrack?.let { if (it.state == AudioTrack.STATE_INITIALIZED) return it }
            val minBuf = AudioTrack.getMinBufferSize(
                VolcSpeechProtocol.TTS_SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(VolcSpeechProtocol.TTS_SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(maxOf(minBuf * 2, 16384))
                .build()
            audioTrack = track
            return track
        }
    }

    @SuppressLint("MissingPermission")
    fun startLiveSession(key: String, spk: String, cb: LiveVoiceCallbacks): Boolean {
        if (active) return true
        apiKey = key.trim()
        speaker = spk.trim().ifEmpty { VolcSpeechProtocol.TTS_DEFAULT_SPEAKER }
        callbacks = cb
        if (apiKey.isEmpty()) {
            cb.onError("请先填写火山引擎 API Key")
            return false
        }
        vad.reset()
        echoMuteUntilMs = 0L
        synchronized(pendingLock) { pendingChunks.clear() }
        synchronized(bargeLock) { bargePreRoll.clear() }
        latestTranscript = ""
        lastEmittedTranscript = ""
        active = true

        return try {
            ensureMediaLoudspeakerRoute()
            ensureAudioTrack()
            startRecorder()
            openAsrSocket()
            postMain { cb.onStatus("我在听") }
            true
        } catch (e: Exception) {
            Log.e(tag, "startLiveSession failed: ${e.javaClass.simpleName}")
            stopLiveSession()
            cb.onError("实时语音启动失败 (${e.message})")
            false
        }
    }

    @SuppressLint("MissingPermission")
    private fun startRecorder() {
        val minBuf = AudioRecord.getMinBufferSize(
            VolcSpeechProtocol.ASR_SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val rec = AudioRecord(
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            VolcSpeechProtocol.ASR_SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            maxOf(minBuf * 2, captureChunkBytes * 6)
        )
        if (rec.state != AudioRecord.STATE_INITIALIZED) {
            rec.release()
            throw IllegalStateException("AudioRecord init failed")
        }
        val aecAvail = AcousticEchoCanceler.isAvailable()
        if (aecAvail) {
            aec = AcousticEchoCanceler.create(rec.audioSessionId)?.apply { enabled = true }
        }
        val nsAvail = NoiseSuppressor.isAvailable()
        if (nsAvail) {
            ns = NoiseSuppressor.create(rec.audioSessionId)?.apply { enabled = true }
        }
        Log.i(tag, "AudioRecord ready mode=${audioManager.mode} AEC=$aecAvail/${aec?.enabled} NS=$nsAvail/${ns?.enabled}")
        audioRecord = rec
        rec.startRecording()

        val t = Thread({
            val buf = ByteArray(captureChunkBytes)
            while (active && !Thread.currentThread().isInterrupted) {
                val read = rec.read(buf, 0, captureChunkBytes)
                if (read > 0) {
                    val chunk = if (read == captureChunkBytes) buf.copyOf() else buf.copyOfRange(0, read)
                    processMicChunk(chunk)
                }
            }
        }, "XiaoMicCapture")
        t.priority = Thread.MAX_PRIORITY - 1
        recordThread = t
        t.start()
    }

    private fun processMicChunk(chunk: ByteArray) {
        if (!active) return
        val now = System.currentTimeMillis()
        val inEchoGuard = speaking || now < echoMuteUntilMs

        // Echo Gate: MODE_NORMAL + USAGE_MEDIA loudspeaker often bypasses OEM hardware AEC reference
        // paths (e.g. Huawei Nova 7 / HarmonyOS 4.2). Block raw echo from reaching cloud ASR while
        // speaking (+500 ms room decay tail), only re-opening immediately on sustained loud barge-in.
        if (inEchoGuard) {
            synchronized(bargeLock) {
                bargePreRoll.addLast(chunk)
                while (bargePreRoll.size > 12) bargePreRoll.removeFirst() // ~480 ms pre-roll
            }
            if (speaking && now - ttsStartedAt > 850L) {
                val ev = vad.processFrame(chunk, captureChunkMs, ttsPlaying = true)
                if (ev == VadEvent.BARGE_IN) {
                    Log.i(tag, "VAD barge-in triggered (forwarding pre-roll)")
                    val preRoll = synchronized(bargeLock) {
                        val copy = bargePreRoll.toList()
                        bargePreRoll.clear()
                        copy
                    }
                    stopSpeaking()
                    echoMuteUntilMs = System.currentTimeMillis() + 80L
                    synchronized(pendingLock) {
                        pendingChunks.clear()
                        for (c in preRoll) pendingChunks.addLast(c)
                    }
                    openAsrSocket()
                    postMain { callbacks?.onBargeIn() }
                }
            }
            return
        }

        val ws = asrSocket
        if (ws != null && asrReady) {
            val frame = VolcSpeechProtocol.encodeAsrAudioFrame(chunk, isLast = false)
            ws.send(frame.toByteString())
        } else {
            if (!asrConnected) scheduleAsrReconnect(120)
            synchronized(pendingLock) {
                pendingChunks.addLast(chunk)
                while (pendingChunks.size > 30) pendingChunks.removeFirst()
            }
        }
    }

    private fun flushPendingAudio(ws: WebSocket) {
        val batch = synchronized(pendingLock) {
            val list = pendingChunks.toList()
            pendingChunks.clear()
            list
        }
        for (c in batch) {
            ws.send(VolcSpeechProtocol.encodeAsrAudioFrame(c, isLast = false).toByteString())
        }
    }

    private fun handleAsrJsonText(jsonText: String) {
        if (speaking || System.currentTimeMillis() < echoMuteUntilMs) return
        val parsed = VolcSpeechProtocol.parseAsrJson(jsonText)
        if (parsed.text.isEmpty() && parsed.utteranceText.isEmpty()) return
        val textNow = parsed.text.ifEmpty { parsed.utteranceText }
        if (textNow != latestTranscript) {
            latestTranscript = textNow
            postMain { callbacks?.onPartialText(textNow) }
        }
        // Instant 0 ms commit for emergency stop phrases
        if (isLocalStopPhrase(textNow)) {
            commitUtterance(textNow, "stop_fast")
            return
        }
        endGraceRunnable?.let { mainHandler.removeCallbacks(it) }
        val snap = textNow
        if (parsed.hasDefinite && parsed.utteranceText.isNotEmpty()) {
            // Brief 420 ms merge window so comma pauses inside a long sentence aren't cut off prematurely
            val defSnap = parsed.utteranceText
            val r = Runnable {
                if (active && latestTranscript == snap && defSnap.isNotEmpty()) {
                    commitUtterance(defSnap, "definite")
                }
            }
            endGraceRunnable = r
            mainHandler.postDelayed(r, 420)
            return
        }
        val r = Runnable {
            if (active && latestTranscript == snap && snap.isNotEmpty()) {
                commitUtterance(snap, "idle")
            }
        }
        endGraceRunnable = r
        mainHandler.postDelayed(r, 1500)
    }

    private fun commitUtterance(text: String, source: String) {
        endGraceRunnable?.let { mainHandler.removeCallbacks(it) }
        val finalText = text.trim()
        latestTranscript = ""
        if (!active || finalText.isEmpty() || finalText == lastEmittedTranscript) return
        lastEmittedTranscript = finalText
        Log.i(tag, "ASR commit($source) len=${finalText.length}")
        postMain { callbacks?.onUtteranceReady(finalText) }
        lastEmittedTranscript = ""
        openAsrSocket()
    }

    private fun scheduleAsrReconnect(delayMs: Long) {
        if (!active) return
        postMain {
            reconnectRunnable?.let { mainHandler.removeCallbacks(it) }
            val r = Runnable {
                if (active && !asrConnected) openAsrSocket()
            }
            reconnectRunnable = r
            mainHandler.postDelayed(r, delayMs)
        }
    }

    private fun openAsrSocket() {
        closeAsrSocket()
        val myEpoch = asrEpoch.incrementAndGet()
        asrReady = false
        asrConnected = false
        latestTranscript = ""

        val req = Request.Builder()
            .url(VolcSpeechProtocol.ASR_WS_URL)
            .header("X-Api-Key", apiKey)
            .header("X-Api-Resource-Id", VolcSpeechProtocol.ASR_RESOURCE_ID)
            .header("X-Api-Connect-Id", "xiao-${System.currentTimeMillis()}")
            .build()

        val ws = httpClient.newWebSocket(req, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (myEpoch != asrEpoch.get()) {
                    webSocket.close(1000, "stale")
                    return
                }
                Log.i(tag, "Volc ASR WS opened")
                asrConnected = true
                val startBytes = VolcSpeechProtocol.buildAsrStartPayload().toByteArray(Charsets.UTF_8)
                webSocket.send(VolcSpeechProtocol.encodeAsrStartFrame(startBytes).toByteString())
                asrReady = true
                flushPendingAudio(webSocket)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (myEpoch != asrEpoch.get()) return
                handleAsrJsonText(text)
            }

            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                if (myEpoch != asrEpoch.get()) return
                when (val parsed = VolcSpeechProtocol.parseAsrFrame(bytes.toByteArray())) {
                    is VolcSpeechProtocol.AsrFrame.Error -> {
                        Log.w(tag, "ASR server err=${parsed.errorCode}")
                        if (parsed.errorCode == 45000081L) {
                            scheduleAsrReconnect(200)
                        } else {
                            postMain { callbacks?.onError("豆包 ASR 错误 (${parsed.errorCode})") }
                        }
                    }
                    is VolcSpeechProtocol.AsrFrame.Result -> {
                        if (!parsed.compressed && parsed.rawBytes.isNotEmpty()) {
                            handleAsrJsonText(parsed.rawBytes.toString(Charsets.UTF_8))
                        }
                    }
                    VolcSpeechProtocol.AsrFrame.Unknown -> Unit
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (myEpoch != asrEpoch.get()) return
                asrReady = false
                asrConnected = false
                scheduleAsrReconnect(250)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (myEpoch != asrEpoch.get()) return
                Log.w(tag, "Volc ASR WS fail: ${t.javaClass.simpleName}")
                asrReady = false
                asrConnected = false
                if (active) scheduleAsrReconnect(600)
            }
        })
        asrSocket = ws
    }

    private fun closeAsrSocket() {
        val ws = asrSocket
        asrSocket = null
        asrReady = false
        asrConnected = false
        try { ws?.close(1000, "reset") } catch (_: Exception) {}
    }

    suspend fun speak(
        text: String,
        apiKeyOverride: String? = null,
        speakerOverride: String? = null
    ): TtsResult = withContext(Dispatchers.IO) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return@withContext TtsResult.CANCELLED
        val key = (apiKeyOverride ?: apiKey).trim()
        val spk = (speakerOverride ?: speaker).trim().ifEmpty { VolcSpeechProtocol.TTS_DEFAULT_SPEAKER }
        if (key.isEmpty()) return@withContext TtsResult.ERROR

        stopSpeaking()
        val myEpoch = ttsEpoch.get()

        val track = try {
            ensureMediaLoudspeakerRoute()
            ensureAudioTrack().also {
                if (myEpoch != ttsEpoch.get()) return@withContext TtsResult.CANCELLED
                it.setVolume(1.0f)
                it.play()
            }
        } catch (e: Exception) {
            Log.e(tag, "AudioTrack start fail: ${e.javaClass.simpleName}")
            return@withContext if (myEpoch != ttsEpoch.get()) TtsResult.CANCELLED else TtsResult.ERROR
        }

        val req = Request.Builder()
            .url(VolcSpeechProtocol.TTS_HTTP_URL)
            .header("Content-Type", "application/json")
            .header("X-Api-Key", key)
            .header("X-Api-Resource-Id", VolcSpeechProtocol.TTS_RESOURCE_ID)
            .post(VolcSpeechProtocol.buildTtsRequestBody(trimmed, spk).toRequestBody(jsonMedia))
            .build()

        val call = httpClient.newCall(req)
        activeTtsCall.set(call)
        speaking = true
        ttsStartedAt = System.currentTimeMillis()
        vad.reset()
        postMain { callbacks?.onSpeakingChange(true) }

        var hasAudio = false
        return@withContext try {
            call.execute().use { resp ->
                if (!resp.isSuccessful) {
                    Log.e(tag, "Volc TTS http=${resp.code}")
                    return@use if (myEpoch != ttsEpoch.get()) TtsResult.CANCELLED else TtsResult.ERROR
                }
                val stream = resp.body?.byteStream() ?: return@use TtsResult.ERROR
                val reader = BufferedReader(InputStreamReader(stream, Charsets.UTF_8))
                while (myEpoch == ttsEpoch.get()) {
                    val line = reader.readLine() ?: break
                    val chunk = VolcSpeechProtocol.parseTtsLine(line) ?: continue
                    if (chunk.code != 0 && chunk.code != 20000000) {
                        Log.w(tag, "TTS chunk code=${chunk.code}")
                        continue
                    }
                    if (chunk.audioBase64.isNotEmpty() && myEpoch == ttsEpoch.get()) {
                        hasAudio = true
                        val pcm = try {
                            Base64.decode(chunk.audioBase64, Base64.DEFAULT)
                        } catch (_: Exception) {
                            continue
                        }
                        if (myEpoch == ttsEpoch.get()) {
                            synchronized(trackLock) {
                                if (myEpoch == ttsEpoch.get() && track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                                    track.write(pcm, 0, pcm.size)
                                }
                            }
                        }
                    }
                }
                Log.i(tag, "Volc TTS done http=${resp.code} hasAudio=$hasAudio")
                when {
                    myEpoch != ttsEpoch.get() -> TtsResult.CANCELLED
                    hasAudio -> TtsResult.OK
                    else -> TtsResult.ERROR
                }
            }
        } catch (e: Exception) {
            if (myEpoch != ttsEpoch.get()) TtsResult.CANCELLED
            else {
                Log.e(tag, "Volc TTS err: ${e.javaClass.simpleName}")
                TtsResult.ERROR
            }
        } finally {
            activeTtsCall.compareAndSet(call, null)
            if (myEpoch == ttsEpoch.get()) {
                speaking = false
                // 500 ms room echo tail guard so loudspeaker reverb doesn't self-trigger ASR
                echoMuteUntilMs = System.currentTimeMillis() + 500L
                latestTranscript = ""
                synchronized(pendingLock) { pendingChunks.clear() }
                synchronized(bargeLock) { bargePreRoll.clear() }
                postMain { callbacks?.onSpeakingChange(false) }
                synchronized(trackLock) {
                    try {
                        track.stop()
                        track.flush()
                    } catch (_: Exception) {}
                }
            }
        }
    }

    fun stopSpeaking() {
        ttsEpoch.incrementAndGet()
        activeTtsCall.getAndSet(null)?.cancel()
        speaking = false
        echoMuteUntilMs = maxOf(echoMuteUntilMs, System.currentTimeMillis() + 350L)
        postMain { callbacks?.onSpeakingChange(false) }
        synchronized(trackLock) {
            audioTrack?.let {
                try {
                    it.pause()
                    it.flush()
                    it.stop()
                } catch (_: Exception) {}
            }
        }
    }

    fun stopLiveSession() {
        active = false
        asrEpoch.incrementAndGet()
        postMain {
            endGraceRunnable?.let { mainHandler.removeCallbacks(it) }
            reconnectRunnable?.let { mainHandler.removeCallbacks(it) }
        }
        synchronized(pendingLock) { pendingChunks.clear() }
        stopSpeaking()
        closeAsrSocket()
        recordThread?.interrupt()
        recordThread = null
        try { aec?.release() } catch (_: Exception) {}
        try { ns?.release() } catch (_: Exception) {}
        aec = null
        ns = null
        audioRecord?.let {
            try { it.stop() } catch (_: Exception) {}
            try { it.release() } catch (_: Exception) {}
        }
        audioRecord = null
        vad.reset()
        ensureMediaLoudspeakerRoute()
    }

    fun shutdown() {
        stopLiveSession()
        synchronized(trackLock) {
            try { audioTrack?.release() } catch (_: Exception) {}
            audioTrack = null
        }
        ensureMediaLoudspeakerRoute()
    }
}

/** Lightweight offline system TTS used ONLY when user explicitly picks VoiceMode.LOCAL. */
class LocalTtsHelper(context: Context) {
    private var ready = false
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext) { status ->
        ready = (status == TextToSpeech.SUCCESS)
        if (ready) {
            try { tts?.language = Locale.SIMPLIFIED_CHINESE } catch (_: Exception) {}
        }
    }

    fun speak(text: String, isEn: Boolean = false) {
        speak(text, if (isEn) AppLanguage.EN else AppLanguage.ZH)
    }

    fun speak(text: String, lang: AppLanguage) {
        if (!ready || text.isBlank()) return
        try {
            tts?.language = Locale.forLanguageTag(lang.localeTag)
            tts?.speak(text.trim(), TextToSpeech.QUEUE_FLUSH, null, "xiao-${System.currentTimeMillis()}")
        } catch (_: Exception) {}
    }

    fun stop() {
        try { tts?.stop() } catch (_: Exception) {}
    }

    fun shutdown() {
        try { tts?.stop(); tts?.shutdown() } catch (_: Exception) {}
        tts = null
        ready = false
    }
}
