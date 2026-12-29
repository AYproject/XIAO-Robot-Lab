package com.ayproject.xiaorobotphone.agent

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

/**
 * Shared MP3 loudspeaker player (MODE_NORMAL + USAGE_MEDIA) with instant epoch cancellation
 * and a 500 ms reverb tail guard so loudspeaker output does not self-trigger voice capture.
 */
class LoudspeakerMp3Player(private val context: Context) {
    private val tag = "XiaoMp3Player"
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val playEpoch = AtomicInteger(0)
    private val activeCall = AtomicReference<Call?>(null)
    private val lock = Any()
    private var mediaPlayer: MediaPlayer? = null

    @Volatile var speaking: Boolean = false
        private set
    @Volatile var echoMuteUntilMs: Long = 0L
        private set

    var onSpeakingChange: ((Boolean) -> Unit)? = null

    @Suppress("DEPRECATION")
    private fun ensureMediaRoute() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                audioManager.clearCommunicationDevice()
            } else {
                audioManager.isSpeakerphoneOn = false
            }
            if (audioManager.mode != AudioManager.MODE_NORMAL) {
                audioManager.mode = AudioManager.MODE_NORMAL
            }
        } catch (e: Exception) {
            Log.w(tag, "ensureMediaRoute err: ${e.javaClass.simpleName}")
        }
    }

    fun registerCall(call: Call?): Int {
        stop()
        val epoch = playEpoch.get()
        activeCall.set(call)
        return epoch
    }

    fun playMp3Bytes(bytes: ByteArray, epoch: Int): Boolean {
        if (bytes.isEmpty() || epoch != playEpoch.get()) return false
        return try {
            val file = File(context.cacheDir, "xiao_tts_${epoch}.mp3")
            FileOutputStream(file).use { it.write(bytes) }
            ensureMediaRoute()
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                prepare()
            }
            val doneLatch = java.util.concurrent.CountDownLatch(1)
            player.setOnCompletionListener { doneLatch.countDown() }
            player.setOnErrorListener { _, _, _ ->
                doneLatch.countDown()
                true
            }
            synchronized(lock) {
                if (epoch != playEpoch.get()) {
                    try { player.release() } catch (_: Exception) {}
                    try { file.delete() } catch (_: Exception) {}
                    return false
                }
                mediaPlayer = player
                speaking = true
                mainHandler.post { onSpeakingChange?.invoke(true) }
                player.start()
            }
            doneLatch.await(45, TimeUnit.SECONDS)
            synchronized(lock) {
                if (mediaPlayer === player) mediaPlayer = null
            }
            try { player.release() } catch (_: Exception) {}
            try { file.delete() } catch (_: Exception) {}
            if (epoch == playEpoch.get()) {
                speaking = false
                echoMuteUntilMs = System.currentTimeMillis() + 500L
                mainHandler.post { onSpeakingChange?.invoke(false) }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(tag, "playMp3 err: ${e.javaClass.simpleName}")
            if (epoch == playEpoch.get()) {
                speaking = false
                echoMuteUntilMs = System.currentTimeMillis() + 300L
                mainHandler.post { onSpeakingChange?.invoke(false) }
            }
            false
        } finally {
            activeCall.set(null)
        }
    }

    fun isInEchoGuard(): Boolean = speaking || System.currentTimeMillis() < echoMuteUntilMs

    fun stop() {
        playEpoch.incrementAndGet()
        activeCall.getAndSet(null)?.cancel()
        speaking = false
        echoMuteUntilMs = maxOf(echoMuteUntilMs, System.currentTimeMillis() + 300L)
        synchronized(lock) {
            mediaPlayer?.let {
                try { if (it.isPlaying) it.stop() } catch (_: Exception) {}
                try { it.release() } catch (_: Exception) {}
            }
            mediaPlayer = null
        }
        mainHandler.post { onSpeakingChange?.invoke(false) }
    }
}

private fun wrapPcm16AsWav(pcm: ByteArray, sampleRate: Int = 16000): ByteArray {
    val channels = 1
    val bitsPerSample = 16
    val byteRate = sampleRate * channels * bitsPerSample / 8
    val blockAlign = channels * bitsPerSample / 8
    val totalDataLen = pcm.size + 36
    val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
        put("RIFF".toByteArray(Charsets.US_ASCII))
        putInt(totalDataLen)
        put("WAVE".toByteArray(Charsets.US_ASCII))
        put("fmt ".toByteArray(Charsets.US_ASCII))
        putInt(16)
        putShort(1.toShort()) // PCM
        putShort(channels.toShort())
        putInt(sampleRate)
        putInt(byteRate)
        putShort(blockAlign.toShort())
        putShort(bitsPerSample.toShort())
        put("data".toByteArray(Charsets.US_ASCII))
        putInt(pcm.size)
    }.array()
    return header + pcm
}

/**
 * Global OpenAI Voice Adapter (pure OkHttp, zero extra Gradle dependencies):
 * - STT: Whisper (`POST /v1/audio/transcriptions`) fed by local VAD-gated 16 kHz WAV capture
 * - TTS: OpenAI Speech (`POST /v1/audio/speech`) MP3 played over USAGE_MEDIA loudspeaker
 */
class OpenAiVoiceClient(private val context: Context) {
    private val tag = "XiaoOpenAiVoice"
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val wavMedia = "audio/wav".toMediaType()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val player = LoudspeakerMp3Player(context)
    private val vad = AdaptiveVad(VadOptions(silenceEndMs = 1100))
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private var scope: CoroutineScope? = null
    private var audioRecord: AudioRecord? = null
    private var aec: AcousticEchoCanceler? = null
    private var ns: NoiseSuppressor? = null
    private var recordThread: Thread? = null

    @Volatile private var active = false
    @Volatile private var apiKey = ""
    @Volatile private var sttModel = "whisper-1"
    @Volatile private var ttsVoice = "nova"
    @Volatile private var language = AppLanguage.EN
    @Volatile private var callbacks: LiveVoiceCallbacks? = null

    fun isActive(): Boolean = active
    fun isSpeaking(): Boolean = player.speaking

    @SuppressLint("MissingPermission")
    fun startLiveSession(
        key: String,
        voice: String,
        model: String,
        lang: AppLanguage,
        cb: LiveVoiceCallbacks
    ): Boolean {
        if (active) return true
        val trimmedKey = key.trim()
        if (trimmedKey.isEmpty()) {
            cb.onError("OpenAI voice API key required")
            return false
        }
        apiKey = trimmedKey
        ttsVoice = voice.trim().ifEmpty { "nova" }
        sttModel = model.trim().ifEmpty { "whisper-1" }
        language = lang
        callbacks = cb
        player.onSpeakingChange = { sp -> cb.onSpeakingChange(sp) }
        vad.reset()
        active = true
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        return try {
            val sr = 16000
            val chunkBytes = 1280 // 40 ms
            val minBuf = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val rec = AudioRecord(
                MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                sr,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                maxOf(minBuf * 2, chunkBytes * 6)
            )
            if (rec.state != AudioRecord.STATE_INITIALIZED) {
                rec.release()
                throw IllegalStateException("AudioRecord init failed")
            }
            if (AcousticEchoCanceler.isAvailable()) {
                aec = AcousticEchoCanceler.create(rec.audioSessionId)?.apply { enabled = true }
            }
            if (NoiseSuppressor.isAvailable()) {
                ns = NoiseSuppressor.create(rec.audioSessionId)?.apply { enabled = true }
            }
            audioRecord = rec
            rec.startRecording()

            val t = Thread({
                val buf = ByteArray(chunkBytes)
                val preRoll = ArrayDeque<ByteArray>()
                val capture = ByteArrayOutputStream()
                var capturing = false
                while (active && !Thread.currentThread().isInterrupted) {
                    val read = rec.read(buf, 0, chunkBytes)
                    if (read <= 0) continue
                    val chunk = if (read == chunkBytes) buf.copyOf() else buf.copyOfRange(0, read)
                    if (player.isInEchoGuard()) {
                        capturing = false
                        capture.reset()
                        preRoll.clear()
                        continue
                    }
                    val ev = vad.processFrame(chunk, 40, ttsPlaying = false)
                    if (!capturing) {
                        preRoll.addLast(chunk)
                        while (preRoll.size > 10) preRoll.removeFirst() // 400 ms pre-roll
                        if (ev == VadEvent.SPEECH_START) {
                            capturing = true
                            capture.reset()
                            for (p in preRoll) capture.write(p)
                            preRoll.clear()
                        }
                    } else {
                        capture.write(chunk)
                        if (ev == VadEvent.SPEECH_END || capture.size() >= sr * 2 * 15) {
                            capturing = false
                            val pcm = capture.toByteArray()
                            capture.reset()
                            if (pcm.size >= sr * 2 / 3) { // >= ~330 ms
                                val wav = wrapPcm16AsWav(pcm, sr)
                                scope?.launch { transcribeWav(wav) }
                            }
                        }
                    }
                }
            }, "XiaoOpenAiMic")
            recordThread = t
            t.start()
            mainHandler.post { cb.onStatus(stringsFor(lang).listeningStatus) }
            true
        } catch (e: Exception) {
            Log.e(tag, "start err: ${e.javaClass.simpleName}")
            stopLiveSession()
            cb.onError("OpenAI voice start failed: ${e.message}")
            false
        }
    }

    private fun transcribeWav(wav: ByteArray) {
        if (!active || apiKey.isEmpty()) return
        try {
            val multipart = MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("model", sttModel)
                .addFormDataPart("language", language.wire)
                .addFormDataPart("file", "speech.wav", wav.toRequestBody(wavMedia))
                .build()
            val req = Request.Builder()
                .url("https://api.openai.com/v1/audio/transcriptions")
                .header("Authorization", "Bearer $apiKey")
                .post(multipart)
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    Log.w(tag, "whisper http=${resp.code} bodyLen=${raw.length}")
                    mainHandler.post { callbacks?.onError("Whisper HTTP ${resp.code}") }
                    return
                }
                val text = JSONObject(raw).optString("text", "").trim()
                if (text.isNotEmpty() && active) {
                    Log.i(tag, "whisper ok len=${text.length}")
                    mainHandler.post { callbacks?.onUtteranceReady(text) }
                }
            }
        } catch (e: Exception) {
            Log.w(tag, "whisper err: ${e.javaClass.simpleName}")
        }
    }

    suspend fun speak(text: String, keyOverride: String? = null, voiceOverride: String? = null): TtsResult =
        withContext(Dispatchers.IO) {
            val trimmed = text.trim()
            val key = (keyOverride ?: apiKey).trim()
            val voice = (voiceOverride ?: ttsVoice).trim().ifEmpty { "nova" }
            if (trimmed.isEmpty()) return@withContext TtsResult.CANCELLED
            if (key.isEmpty()) return@withContext TtsResult.ERROR

            val payload = JSONObject()
                .put("model", "tts-1")
                .put("voice", voice)
                .put("input", trimmed)
                .put("response_format", "mp3")
                .toString()
            val req = Request.Builder()
                .url("https://api.openai.com/v1/audio/speech")
                .header("Authorization", "Bearer $key")
                .header("Content-Type", "application/json")
                .post(payload.toRequestBody(jsonMedia))
                .build()
            val call = httpClient.newCall(req)
            val epoch = player.registerCall(call)
            try {
                call.execute().use { resp ->
                    if (!resp.isSuccessful) {
                        Log.e(tag, "tts http=${resp.code}")
                        return@withContext TtsResult.ERROR
                    }
                    val bytes = resp.body?.bytes() ?: return@withContext TtsResult.ERROR
                    if (player.playMp3Bytes(bytes, epoch)) TtsResult.OK else TtsResult.CANCELLED
                }
            } catch (e: Exception) {
                Log.w(tag, "tts err: ${e.javaClass.simpleName}")
                TtsResult.ERROR
            }
        }

    fun stopSpeaking() = player.stop()

    fun stopLiveSession() {
        active = false
        player.stop()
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
        scope?.cancel()
        scope = null
    }

    fun shutdown() = stopLiveSession()
}

/**
 * Global ElevenLabs TTS Adapter (pure OkHttp + LoudspeakerMp3Player, zero extra Gradle deps).
 * Pairs with on-device LocalSttHelper for global speech input (with Echo Gate protection).
 */
class ElevenLabsVoiceClient(private val context: Context) {
    private val tag = "XiaoElevenLabs"
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val player = LoudspeakerMp3Player(context)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    @Volatile private var apiKey = ""
    @Volatile private var voiceId = "21m00Tcm4TlvDq8ikWAM"

    fun isSpeaking(): Boolean = player.speaking
    fun isInEchoGuard(): Boolean = player.isInEchoGuard()

    fun configure(key: String, voice: String, onSpeakingChange: ((Boolean) -> Unit)? = null) {
        apiKey = key.trim()
        voiceId = voice.trim().ifEmpty { "21m00Tcm4TlvDq8ikWAM" }
        player.onSpeakingChange = onSpeakingChange
    }

    suspend fun speak(text: String, keyOverride: String? = null, voiceOverride: String? = null): TtsResult =
        withContext(Dispatchers.IO) {
            val trimmed = text.trim()
            val key = (keyOverride ?: apiKey).trim()
            val vid = (voiceOverride ?: voiceId).trim().ifEmpty { "21m00Tcm4TlvDq8ikWAM" }
            if (trimmed.isEmpty()) return@withContext TtsResult.CANCELLED
            if (key.isEmpty()) return@withContext TtsResult.ERROR

            val payload = JSONObject()
                .put("text", trimmed)
                .put("model_id", "eleven_multilingual_v2")
                .toString()
            val req = Request.Builder()
                .url("https://api.elevenlabs.io/v1/text-to-speech/$vid?output_format=mp3_44100_128")
                .header("xi-api-key", key)
                .header("Content-Type", "application/json")
                .header("Accept", "audio/mpeg")
                .post(payload.toRequestBody(jsonMedia))
                .build()
            val call = httpClient.newCall(req)
            val epoch = player.registerCall(call)
            try {
                call.execute().use { resp ->
                    if (!resp.isSuccessful) {
                        Log.e(tag, "11Labs http=${resp.code}")
                        return@withContext TtsResult.ERROR
                    }
                    val bytes = resp.body?.bytes() ?: return@withContext TtsResult.ERROR
                    if (player.playMp3Bytes(bytes, epoch)) TtsResult.OK else TtsResult.CANCELLED
                }
            } catch (e: Exception) {
                Log.w(tag, "11Labs err: ${e.javaClass.simpleName}")
                TtsResult.ERROR
            }
        }

    fun stopSpeaking() = player.stop()
    fun shutdown() = player.stop()
}
